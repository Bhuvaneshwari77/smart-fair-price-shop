package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface AreaRepository extends JpaRepository<Area, Long> {
    List<Area> findByTalukId(Long talukId);
}
