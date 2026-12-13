package com.smartfps.controller;

import com.smartfps.dto.EntitlementView;
import com.smartfps.entity.*;
import com.smartfps.exception.ApiException;
import com.smartfps.repository.*;
import com.smartfps.service.DistributionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Everything a logged-in customer can see. */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired private CustomerRepository customerRepo;
    @Autowired private ShopRepository shopRepo;
    @Autowired private StockRepository stockRepo;
    @Autowired private DistributionRepository distributionRepo;
    @Autowired private DistributionService distributionService;

    /** Finds the customer who is logged in (id was saved in the session at login). */
    private Customer current(HttpSession session) {
        Long id = (Long) session.getAttribute("userId");
        return customerRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please login again"));
    }

    @GetMapping("/me")
    public Customer me(HttpSession session) {
        return current(session);
    }

    @GetMapping("/ration-card")
    public RationCard rationCard(HttpSession session) {
        return current(session).getRationCard();
    }

    @GetMapping("/entitlement")
    public List<EntitlementView> entitlement(HttpSession session) {
        return distributionService.getEntitlementSummary(current(session).getRationCard());
    }

    @GetMapping("/stock")
    public List<Stock> stock(HttpSession session) {
        Long shopId = current(session).getRationCard().getShop().getId();
        return stockRepo.findByShopId(shopId);
    }

    @GetMapping("/shop-status")
    public Map<String, Object> shopStatus(HttpSession session) {
        Shop shop = current(session).getRationCard().getShop();
        return Map.of("shopName", shop.getName(), "shopCode", shop.getShopCode(), "status", shop.getStatus());
    }

    @GetMapping("/distributions")
    public List<Distribution> history(HttpSession session) {
        Long cardId = current(session).getRationCard().getId();
        return distributionRepo.findByRationCardIdOrderByDistributedOnDesc(cardId);
    }

    /** PUBLIC (no login): find shops by district / taluk / area. */
    @GetMapping("/shops/search")
    public List<Shop> searchShops(@RequestParam(required = false) Long districtId,
                                  @RequestParam(required = false) Long talukId,
                                  @RequestParam(required = false) Long areaId) {
        if (areaId != null) return shopRepo.findByAreaId(areaId);
        if (talukId != null) return shopRepo.findByAreaTalukId(talukId);
        if (districtId != null) return shopRepo.findByAreaTalukDistrictId(districtId);
        throw new ApiException(HttpStatus.BAD_REQUEST, "Please select at least a district");
    }
}
