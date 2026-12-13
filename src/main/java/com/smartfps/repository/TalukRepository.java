package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface TalukRepository extends JpaRepository<Taluk, Long> {
    List<Taluk> findByDistrictId(Long districtId);
}
