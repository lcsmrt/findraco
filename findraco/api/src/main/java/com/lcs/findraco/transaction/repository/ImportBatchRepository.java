package com.lcs.findraco.transaction.repository;

import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.transaction.model.ImportBatch;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportBatchRepository extends JpaRepository<ImportBatch, Long> {

    /** The plan's imports, newest first; only the ones {@code importedById} made when it is given. */
    @EntityGraph(attributePaths = {"importedBy", "undoneBy"})
    @Query("SELECT b FROM ImportBatch b LEFT JOIN b.importedBy u WHERE b.plan = :plan "
            + "AND (:importedById IS NULL OR u.id = :importedById) ORDER BY b.importedAt DESC, b.id DESC")
    Page<ImportBatch> findNewestFirst(
            @Param("plan") Plan plan, @Param("importedById") Long importedById, Pageable pageable);

    /** The import locked until the transaction ends, so two undos of it run one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM ImportBatch b WHERE b.id = :id AND b.plan = :plan")
    Optional<ImportBatch> findByIdAndPlanForUpdate(@Param("id") Long id, @Param("plan") Plan plan);
}
