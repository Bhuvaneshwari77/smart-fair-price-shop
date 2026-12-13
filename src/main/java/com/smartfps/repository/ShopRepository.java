package com.smartfps.repository;

import com.smartfps.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    List<Shop> findByAreaId(Long areaId);
    List<Shop> findByAreaTalukId(Long talukId);
    List<Shop> findByAreaTalukDistrictId(Long districtId);
}
