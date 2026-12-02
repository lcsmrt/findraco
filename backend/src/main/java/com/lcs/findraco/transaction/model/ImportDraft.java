package com.lcs.findraco.transaction.model;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.user.model.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A review in progress: the parsed rows of one statement and the choices made for them, kept for the member who
 * uploaded it (one per member and plan) until it is committed, discarded or untouched for too long.
 */
@Entity
@Table(name = "import_drafts")
public class ImportDraft {
    /** How long a review waits untouched before it is deleted. */
    public static final Duration UNTOUCHED_PERIOD = Duration.ofDays(30);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    private String fileName;

    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    @OneToMany(mappedBy = "draft", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<ImportDraftRow> rows = new ArrayList<>();

    protected ImportDraft() {}

    /** An empty draft of {@code user}'s review of {@code fileName}; rows are added as the file is read. */
    public static ImportDraft open(Plan plan, User user, String fileName, Instant now) {
        ImportDraft draft = new ImportDraft();
        draft.plan = plan;
        draft.user = user;
        draft.fileName = fileName;
        draft.createdAt = now;
        draft.updatedAt = now;
        return draft;
    }

    /** Adds the next row of the file; the importer is who it is attributed to until the review says otherwise. */
    public ImportDraftRow addRow(
            LocalDate date, BigDecimal amount, String sourceText, @Nullable String sourceRef, boolean alreadyImported) {
        ImportDraftRow row = new ImportDraftRow(
                this,
                rows.size(),
                date,
                amount,
                sourceText,
                sourceRef,
                alreadyImported,
                List.of(new Share(user, null)));
        rows.add(row);
        return row;
    }

    /** Drafts last changed at or before this instant are due for deletion when the time is {@code now}. */
    public static Instant expiryCutoff(Instant now) {
        return now.minus(UNTOUCHED_PERIOD);
    }

    /** The draft changed at {@code now}; it expires from here. */
    public void touch(Instant now) {
        updatedAt = now;
    }

    /** How many rows the member changed. */
    public long touchedCount() {
        return rows.stream().filter(ImportDraftRow::isTouched).count();
    }

    public Long getId() {
        return id;
    }

    public Plan getPlan() {
        return plan;
    }

    public User getUser() {
        return user;
    }

    public String getFileName() {
        return fileName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<ImportDraftRow> getRows() {
        return Collections.unmodifiableList(rows);
    }
}
