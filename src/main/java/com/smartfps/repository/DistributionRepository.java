package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface DistributionRepository extends JpaRepository<Distribution, Long> {
    List<Distribution> findByRationCardIdOrderByDistributedOnDesc(Long rationCardId);
    boolean existsByItemId(Long itemId);

    // Total quantity of one item already given to one card in a month
    @Query("SELECT COALESCE(SUM(d.quantity), 0.0) FROM Distribution d WHERE d.rationCard.id = :cardId " +
           "AND d.item.id = :itemId AND d.distMonth = :mon AND d.distYear = :yr")
    Double sumReceived(@Param("cardId") Long cardId, @Param("itemId") Long itemId,
                       @Param("mon") int month, @Param("yr") int year);

    // Admin history search (any filter can be null)
    @Query("SELECT d FROM Distribution d WHERE (:cardNo IS NULL OR d.rationCard.cardNumber = :cardNo) " +
           "AND (:mon IS NULL OR d.distMonth = :mon) AND (:yr IS NULL OR d.distYear = :yr) " +
           "ORDER BY d.distributedOn DESC")
    List<Distribution> search(@Param("cardNo") String cardNo, @Param("mon") Integer month,
                              @Param("yr") Integer year);
}
