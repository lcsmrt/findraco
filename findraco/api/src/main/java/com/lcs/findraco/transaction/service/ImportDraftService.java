package com.lcs.findraco.transaction.service;

import com.lcs.findraco.category.model.Category;
import com.lcs.findraco.category.service.CategoryService;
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
import com.lcs.findraco.transaction.model.ImportRowChange;
import com.lcs.findraco.transaction.model.Share;
import com.lcs.findraco.transaction.model.SplitMode;
import com.lcs.findraco.transaction.model.Transaction;
import com.lcs.findraco.transaction.model.TransactionKind;
import com.lcs.findraco.transaction.repository.ImportDraftRepository;
import com.lcs.findraco.transaction.repository.TransactionRepository;
import com.lcs.findraco.transaction.request.ChangeImportRowRequest;
import com.lcs.findraco.transaction.request.TransactionParticipantRequest;
import com.lcs.findraco.transaction.response.ImportDraftResponse;
import com.lcs.findraco.transaction.response.ImportDraftRowResponse;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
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
    private final CategoryService categoryService;
    private final TransactionService transactionService;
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
            CategoryService categoryService,
            TransactionService transactionService,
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
        this.categoryService = categoryService;
        this.transactionService = transactionService;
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
        if (parsed.rows().isEmpty()) {
            throw new TransactionExceptions.ImportFileEmptyException();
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
        return draftResponse(draft, candidates);
    }

    /** Deletes the drafts that nobody changed since {@code cutoff}, with their rows; answers how many went. */
    @Transactional
    public int deleteUntouchedSince(Instant cutoff) {
        return draftRepository.deleteUntouchedSince(cutoff);
    }

    /** The caller's draft, with the link candidates each row has now. */
    @Transactional(readOnly = true)
    public ImportDraftResponse get(PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        ImportDraft draft = find(ctx);
        return draftResponse(draft, linkMatcher.candidates(draft.getPlan(), draft.getRows()));
    }

    /**
     * Stores what the member chose for one row of their draft. The row answers only after the change is stored, and a
     * row that would create an invalid transaction is refused here, not at the commit.
     */
    @Transactional
    public ImportDraftRowResponse changeRow(Long rowId, ChangeImportRowRequest request, PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        ImportDraft draft = find(ctx);
        ImportDraftRow row = draft.getRows().stream()
                .filter(candidate -> candidate.getId().equals(rowId))
                .findFirst()
                .orElseThrow(
                        () -> new TransactionExceptions.ImportDraftNotFoundException("The row is not in your import."));
        Plan plan = entityManager.getReference(Plan.class, ctx.planId());

        List<Transaction> candidates =
                linkMatcher.candidates(plan, List.of(row)).getOrDefault(rowId, List.of());
        List<Transaction> near =
                linkMatcher.nearMatches(plan, List.of(row), takenByRow(draft)).getOrDefault(rowId, List.of());
        Transaction target = request.action() == ImportAction.LINK
                ? linkTarget(
                        request,
                        Stream.concat(candidates.stream(), near.stream()).toList(),
                        draft,
                        row)
                : null;
        Category category = request.categoryId() == null ? null : categoryService.findById(request.categoryId(), ctx);
        List<Share> people = transactionService
                .requestedSplit(participants(request), SplitMode.EQUAL, TransactionService.KeptParties.NONE, ctx)
                .shares();

        row.change(
                new ImportRowChange(request.action(), request.description(), category, request.kind(), people, target));
        if (row.getAction() == ImportAction.IMPORT) {
            // The transaction the commit will create must be valid as chosen; building it states why not.
            Transaction.create(ImportRowTransactions.draftOf(
                    row, plan, entityManager.getReference(User.class, ctx.userId()), people));
        }
        draft.touch(clock.instant());
        return ImportDraftRowResponse.from(
                row,
                offered(draft, Map.of(rowId, candidates)).get(rowId),
                offered(draft, Map.of(rowId, near)).get(rowId),
                today());
    }

    private ImportDraftResponse draftResponse(ImportDraft draft, Map<Long, List<Transaction>> candidates) {
        Map<Long, List<Transaction>> near =
                linkMatcher.nearMatches(draft.getPlan(), draft.getRows(), takenByRow(draft));
        return ImportDraftResponse.from(draft, offered(draft, candidates), offered(draft, near), today());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    /** Deletes the caller's draft and its rows. */
    @Transactional
    public void discard(PlanContext ctx) {
        planAuthorization.requireCanCreateTransaction(ctx.role());
        draftRepository.delete(find(ctx));
    }

    private static Transaction linkTarget(
            ChangeImportRowRequest request, List<Transaction> candidates, ImportDraft draft, ImportDraftRow row) {
        Transaction target = candidates.stream()
                .filter(candidate -> candidate.getId().equals(request.linkTransactionId()))
                .findFirst()
                .orElseThrow(() -> new TransactionExceptions.ImportRowInvalidException(
                        "A link needs one of the row's candidate or near-match transactions."));
        if (linkedByOtherRows(draft, row).contains(target.getId())) {
            throw new TransactionExceptions.ImportRowInvalidException(
                    "Another row of this import already links that transaction.");
        }
        return target;
    }

    /** The candidates each row may still be linked to: one a different row already links is not offered. */
    private static Map<Long, List<Transaction>> offered(ImportDraft draft, Map<Long, List<Transaction>> candidates) {
        Map<Long, List<Transaction>> offered = new HashMap<>();
        for (ImportDraftRow row : draft.getRows()) {
            Set<Long> taken = linkedByOtherRows(draft, row);
            offered.put(
                    row.getId(),
                    candidates.getOrDefault(row.getId(), List.of()).stream()
                            .filter(candidate -> !taken.contains(candidate.getId()))
                            .toList());
        }
        return offered;
    }

    private static Map<Long, Set<Long>> takenByRow(ImportDraft draft) {
        Map<Long, Set<Long>> taken = new HashMap<>();
        draft.getRows().forEach(row -> taken.put(row.getId(), linkedByOtherRows(draft, row)));
        return taken;
    }

    private static Set<Long> linkedByOtherRows(ImportDraft draft, ImportDraftRow row) {
        Set<Long> taken = new HashSet<>();
        for (ImportDraftRow other : draft.getRows()) {
            if (!other.getId().equals(row.getId())
                    && other.getAction() == ImportAction.LINK
                    && other.getLinkTransaction() != null) {
                taken.add(other.getLinkTransaction().getId());
            }
        }
        return taken;
    }

    private static List<TransactionParticipantRequest> participants(ChangeImportRowRequest request) {
        return request.people().stream()
                .map(person -> new TransactionParticipantRequest(person.memberId(), person.contactId(), null))
                .toList();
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

    /** The caller's draft with its rows' people, or 404; a draft is its owner's alone. */
    ImportDraft find(PlanContext ctx) {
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
