package com.smartfps.controller;

import com.smartfps.entity.*;
import com.smartfps.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Public APIs used by the District -> Taluk -> Area dropdowns. */
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    @Autowired private DistrictRepository districtRepo;
    @Autowired private TalukRepository talukRepo;
    @Autowired private AreaRepository areaRepo;

    @GetMapping("/districts")
    public List<District> districts() {
        return districtRepo.findAll();
    }

    @GetMapping("/taluks")
    public List<Taluk> taluks(@RequestParam Long districtId) {
        return talukRepo.findByDistrictId(districtId);
    }

    @GetMapping("/areas")
    public List<Area> areas(@RequestParam Long talukId) {
        return areaRepo.findByTalukId(talukId);
    }
}
