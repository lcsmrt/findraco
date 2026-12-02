package com.lcs.findraco.transaction.service;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.plan.service.PlanAuthorization;
import com.lcs.findraco.plan.service.PlanContext;
import com.lcs.findraco.plan.service.PlanService;
import com.lcs.findraco.shared.ratelimit.RateLimit;
import com.lcs.findraco.shared.ratelimit.RateLimiter;
import com.lcs.findraco.transaction.config.ImportProperties;
import com.lcs.findraco.transaction.exception.TransactionExceptions;
import com.lcs.findraco.transaction.importer.ImportError;
import com.lcs.findraco.transaction.importer.ImportLimits;
import com.lcs.findraco.transaction.importer.ImportedRow;
import com.lcs.findraco.transaction.importer.ParseResult;
import com.lcs.findraco.transaction.importer.StatementParserRegistry;
import com.lcs.findraco.transaction.model.ImportAction;
import com.lcs.findraco.transaction.model.ImportDraft;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionKind;
import com.lcs.findraco.transaction.repository.ImportDraftRepository;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.transaction.response.ImportDraftResponse;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * A member's import review: an upload parses the file with the registry and stores a draft of its rows with a
 * proposed action each; nothing reaches the plan's transactions until the draft is committed. The file is checked for
 * size, the caller for rate and role, and one invalid line rejects the whole file.
 */
@Service
public class ImportDraftService {

    private static final int FILE_NAME_LENGTH = 255;

    private final ImportDraftRepository draftRepository;
    private final TransactionRepository transactionRepository;
    private final StatementParserRegistry registry;
    private final PlanAuthorization planAuthorization;
    private final RateLimiter rateLimiter;
    private final EntityManager entityManager;
    private final ImportProperties properties;
    private final ImportLinkMatcher linkMatcher;
    private final ImportMemory memory;
    private final PlanService planService;
    private final Clock clock;

    public ImportDraftService(
            ImportDraftRepository draftRepository,
            TransactionRepository transactionRepository,
            StatementParserRegistry registry,
            PlanAuthorization planAuthorization,
            RateLimiter rateLimiter,
            EntityManager entityManager,
            ImportProperties properties,
            ImportLinkMatcher linkMatcher,
            ImportMemory memory,
            PlanService planService,
            Clock clock) {
        this.draftRepository = draftRepository;
        this.transactionRepository = transactionRepository;
        this.registry = registry;
        this.planAuthorization = planAuthorization;
        this.rateLimiter = rateLimiter;
        this.entityManager = entityManager;
        this.properties = properties;
        this.linkMatcher = linkMatcher;
        this.memory = memory;
        this.planService = planService;
        this.clock = clock;
    }

    /** Reads the file into a new draft of the caller's, or refuses it; a member has one draft per plan. */
    @Transactional
    public ImportDraftResponse open(MultipartFile file, PlanContext ctx) {
        if (file.getSize() > properties.maxBytes()) {
            throw new TransactionExceptions.ImportFileTooLargeException(properties.maxBytes());
        }
        rateLimiter.consume(RateLimit.IMPORT_USER, String.valueOf(ctx.userId()));
        planAuthorization.requireCanCreateTransaction(ctx.role());

        Plan plan = entityManager.getReference(Plan.class, ctx.planId());
        User user = entityManager.getReference(User.class, ctx.userId());
        if (draftRepository.existsByPlanAndUser(plan, user)) {
            throw new TransactionExceptions.ImportDraftExistsException();
        }

        ParseResult parsed =
                registry.parse(content(file), new ImportLimits(properties.maxRows(), properties.maxErrors()));
        if (!parsed.errors().isEmpty()) {
            boolean capped = parsed.errors().size() > properties.maxErrors();
            List<ImportError> listed = capped ? parsed.errors().subList(0, properties.maxErrors()) : parsed.errors();
            throw new TransactionExceptions.ImportRowsInvalidException(List.copyOf(listed), capped);
        }

        Set<String> stored = transactionRepository.findExistingSourceRefs(
                plan,
                parsed.rows().stream()
                        .map(ImportedRow::sourceRef)
                        .filter(Objects::nonNull)
                        .toList());
        ImportDraft draft = ImportDraft.open(plan, user, fileName(file), clock.instant());
        Set<String> seenInFile = new HashSet<>();
        for (ImportedRow row : parsed.rows()) {
            // A reference already stored, or repeated earlier in this file, is the same bank row.
            boolean alreadyImported =
                    row.sourceRef() != null && (stored.contains(row.sourceRef()) || !seenInFile.add(row.sourceRef()));
            draft.addRow(row.date(), row.amount(), row.sourceText(), row.sourceRef(), alreadyImported);
        }
        save(draft);

        Map<Long, List<Transaction>> candidates = linkMatcher.candidates(plan, draft.getRows());
        linkMatcher.propose(draft.getRows(), candidates);
        proposeKinds(draft, ctx);
        memory.suggest(ctx, draft.getRows());
        return ImportDraftResponse.from(draft, candidates);
    }

    /** The caller's draft, with the link candidates each row has now. */
    @Transactional(readOnly = true)
    public ImportDraftResponse get(PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        ImportDraft draft = find(ctx);
        return ImportDraftResponse.from(draft, linkMatcher.candidates(draft.getPlan(), draft.getRows()));
    }

    /** A card bill payment, or a Pix to or from a member, comes with its kind and no category (AD-030). */
    private void proposeKinds(ImportDraft draft, PlanContext ctx) {
        List<String> memberNames = planService.findMemberships(ctx.planId()).stream()
                .map(membership -> membership.getUser().getName())
                .toList();
        for (ImportDraftRow row : draft.getRows()) {
            if (row.getAction() != ImportAction.IMPORT) {
                continue;
            }
            TransactionKind proposed = NeutralMovementRules.propose(row.getSourceText(), memberNames);
            if (proposed != null) {
                row.proposeKind(proposed);
            }
        }
    }

    private ImportDraft find(PlanContext ctx) {
        Plan plan = entityManager.getReference(Plan.class, ctx.planId());
        User user = entityManager.getReference(User.class, ctx.userId());
        ImportDraft draft = draftRepository
                .findByPlanAndUser(plan, user)
                .orElseThrow(TransactionExceptions.ImportDraftNotFoundException::new);
        draftRepository.fetchPeople(draft);
        return draft;
    }

    /** Two uploads of one member racing meet at the unique key: the loser is refused as the second upload is. */
    private void save(ImportDraft draft) {
        try {
            draftRepository.saveAndFlush(draft);
        } catch (DataIntegrityViolationException e) {
            throw new TransactionExceptions.ImportDraftExistsException();
        }
    }

    private static String fileName(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            return "statement";
        }
        return name.length() > FILE_NAME_LENGTH ? name.substring(0, FILE_NAME_LENGTH) : name;
    }

    private static byte[] content(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read the uploaded file.", e);
        }
    }
}
