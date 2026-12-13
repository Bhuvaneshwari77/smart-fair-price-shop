package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface EntitlementRepository extends JpaRepository<Entitlement, Long> {
    List<Entitlement> findByCardType(String cardType);
    Optional<Entitlement> findByCardTypeAndItemId(String cardType, Long itemId);
    void deleteByItemId(Long itemId);
}
