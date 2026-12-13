package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface RationCardRepository extends JpaRepository<RationCard, Long> {
    Optional<RationCard> findByCardNumber(String cardNumber);
}
