package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByShopId(Long shopId);
    Optional<Stock> findByShopIdAndItemId(Long shopId, Long itemId);
    void deleteByItemId(Long itemId);

    // Locks the row so two people cannot take the last stock at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Stock s WHERE s.shop.id = :shopId AND s.item.id = :itemId")
    Optional<Stock> findForUpdate(@Param("shopId") Long shopId, @Param("itemId") Long itemId);
}
