package com.smartfps.service;

import com.smartfps.dto.DistributionRequest;
import com.smartfps.dto.EntitlementView;
import com.smartfps.entity.*;
import com.smartfps.exception.ApiException;
import com.smartfps.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** All the business rules for entitlement and distribution live here. */
@Service
public class DistributionService {

    @Autowired private RationCardRepository cardRepo;
    @Autowired private ShopRepository shopRepo;
    @Autowired private RationItemRepository itemRepo;
    @Autowired private EntitlementRepository entitlementRepo;
    @Autowired private StockRepository stockRepo;
    @Autowired private DistributionRepository distributionRepo;

    /** Monthly quantity allowed for this card (multiplied by family size if perMember). */
    private double entitledQuantity(Entitlement e, RationCard card) {
        return e.isPerMember() ? e.getQuantity() * card.getFamilyMembers() : e.getQuantity();
    }

    /** Quantity already given to this card for this item in the current month. */
    private double receivedThisMonth(RationCard card, Long itemId) {
        LocalDate today = LocalDate.now();
        Double sum = distributionRepo.sumReceived(card.getId(), itemId, today.getMonthValue(), today.getYear());
        return sum == null ? 0 : sum;
    }

    /** Builds the Entitled / Received / Remaining table for a card. */
    public List<EntitlementView> getEntitlementSummary(RationCard card) {
        List<EntitlementView> list = new ArrayList<>();
        for (Entitlement e : entitlementRepo.findByCardType(card.getCardType())) {
            double entitled = entitledQuantity(e, card);
            double received = receivedThisMonth(card, e.getItem().getId());
            double remaining = Math.max(0, entitled - received);
            list.add(new EntitlementView(e.getItem().getId(), e.getItem().getName(),
                    e.getItem().getUnit(), entitled, received, remaining));
        }
        return list;
    }

    /**
     * Gives ration to a card. Everything below happens in ONE transaction:
     * if any step fails, nothing is saved.
     */
    @Transactional
    public Distribution distribute(DistributionRequest req) {
        // 1. Shop must exist and be OPEN
        Shop shop = shopRepo.findById(req.shopId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Shop not found"));
        if (!"OPEN".equals(shop.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Shop is CLOSED. Distribution is not allowed.");
        }

        // 2. Card must exist and belong to this shop
        RationCard card = cardRepo.findByCardNumber(req.cardNumber().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ration card not found"));
        if (!card.getShop().getId().equals(shop.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "This card belongs to another shop: " + card.getShop().getName());
        }

        // 3. Item must exist and be allowed for this card type
        RationItem item = itemRepo.findById(req.itemId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Item not found"));
        Entitlement entitlement = entitlementRepo.findByCardTypeAndItemId(card.getCardType(), item.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        item.getName() + " is not allowed for card type " + card.getCardType()));

        // 4. DUPLICATE CHECK: remaining = entitlement - already distributed this month
        double entitled = entitledQuantity(entitlement, card);
        double received = receivedThisMonth(card, item.getId());
        double remaining = entitled - received;
        if (req.quantity() > remaining + 0.0001) {
            throw new ApiException(HttpStatus.CONFLICT, String.format(
                    "Already received. Remaining this month: %.2f %s", Math.max(0, remaining), item.getUnit()));
        }

        // 5. STOCK CHECK (row is locked until this transaction ends)
        Stock stock = stockRepo.findForUpdate(shop.getId(), item.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No stock available for " + item.getName()));
        if (stock.getQuantity() < req.quantity()) {
            throw new ApiException(HttpStatus.CONFLICT, String.format(
                    "Not enough stock. Available: %.2f %s", stock.getQuantity(), item.getUnit()));
        }

        // 6. Reduce stock and save the distribution record
        stock.setQuantity(stock.getQuantity() - req.quantity());
        stock.setUpdatedAt(LocalDateTime.now());
        stockRepo.save(stock);

        LocalDate today = LocalDate.now();
        Distribution d = new Distribution();
        d.setRationCard(card);
        d.setShop(shop);
        d.setItem(item);
        d.setQuantity(req.quantity());
        d.setDistMonth(today.getMonthValue());
        d.setDistYear(today.getYear());
        d.setDistributedOn(LocalDateTime.now());
        return distributionRepo.save(d);
    }
}
