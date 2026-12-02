package com.lcs.findraco.transaction.repository;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.model.ImportDraft;
import com.lcs.findraco.transaction.model.ImportDraftRow;
import com.lcs.findraco.user.model.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportDraftRepository extends JpaRepository<ImportDraft, Long> {

    /** A member's draft of a plan with its rows and what their responses read besides the people. */
    @EntityGraph(attributePaths = {"rows", "rows.category.owner", "rows.category.parent.owner", "rows.linkTransaction"})
    Optional<ImportDraft> findByPlanAndUser(Plan plan, User user);

    /** Deletes the drafts last changed at or before {@code cutoff}; the database carries their rows and people. */
    @Modifying
    @Query("DELETE FROM ImportDraft d WHERE d.updatedAt <= :cutoff")
    int deleteUntouchedSince(@Param("cutoff") Instant cutoff);

    boolean existsByPlanAndUser(Plan plan, User user);

    /** Loads the people of a draft's rows in one query; collections come apart from the rows so the bags do not clash. */
    @Query("SELECT DISTINCT r FROM ImportDraftRow r LEFT JOIN FETCH r.people p "
            + "LEFT JOIN FETCH p.member LEFT JOIN FETCH p.contact WHERE r.draft = :draft")
    List<ImportDraftRow> fetchPeople(@Param("draft") ImportDraft draft);
}
