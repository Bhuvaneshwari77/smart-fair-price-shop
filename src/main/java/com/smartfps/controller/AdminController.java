package com.smartfps.controller;

import com.smartfps.dto.DistributionRequest;
import com.smartfps.dto.EntitlementView;
import com.smartfps.entity.*;
import com.smartfps.exception.ApiException;
import com.smartfps.repository.*;
import com.smartfps.service.DistributionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Everything the admin can do. Protected by AuthInterceptor (ADMIN role only). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // Small request classes (records) used only by this controller
    public record ShopRequest(String shopCode, String name, Long areaId) { }
    public record StatusRequest(String status) { }
    public record StockRequest(double quantity) { }
    public record RationCardRequest(String cardNumber, String cardType, int familyMembers,
                                    String address, Long shopId) { }

    @Autowired private RationItemRepository itemRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private ShopRepository shopRepo;
    @Autowired private AreaRepository areaRepo;
    @Autowired private StockRepository stockRepo;
    @Autowired private EntitlementRepository entitlementRepo;
    @Autowired private RationCardRepository cardRepo;
    @Autowired private DistributionRepository distributionRepo;
    @Autowired private DistributionService distributionService;

    private ApiException notFound(String what) {
        return new ApiException(HttpStatus.NOT_FOUND, what + " not found");
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
    }

    // ===================== 1. RATION ITEMS =====================
    @GetMapping("/items")
    public List<RationItem> getItems() {
        return itemRepo.findAll();
    }

    @PostMapping("/items")
    public RationItem addItem(@RequestBody RationItem data) {
        requireText(data.getName(), "Item name");
        requireText(data.getUnit(), "Unit");
        RationItem item = new RationItem(data.getName().trim(), data.getUnit().trim(), data.getPricePerUnit());
        return itemRepo.save(item);
    }

    @PutMapping("/items/{id}")
    public RationItem updateItem(@PathVariable Long id, @RequestBody RationItem data) {
        RationItem item = itemRepo.findById(id).orElseThrow(() -> notFound("Item"));
        requireText(data.getName(), "Item name");
        requireText(data.getUnit(), "Unit");
        item.setName(data.getName().trim());
        item.setUnit(data.getUnit().trim());
        item.setPricePerUnit(data.getPricePerUnit());
        return itemRepo.save(item);
    }

    @DeleteMapping("/items/{id}")
    @Transactional
    public Map<String, String> deleteItem(@PathVariable Long id) {
        if (!itemRepo.existsById(id)) throw notFound("Item");
        if (distributionRepo.existsByItemId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot delete: this item has distribution records");
        }
        stockRepo.deleteByItemId(id);
        entitlementRepo.deleteByItemId(id);
        itemRepo.deleteById(id);
        return Map.of("message", "Item deleted");
    }

    // ===================== 2. CUSTOMERS =====================
    @GetMapping("/customers")
    public List<Customer> getCustomers() {
        return customerRepo.findAll();
    }

    @GetMapping("/customers/{id}")
    public Customer getCustomer(@PathVariable Long id) {
        return customerRepo.findById(id).orElseThrow(() -> notFound("Customer"));
    }

    @PutMapping("/customers/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Map<String, String> data) {
        Customer c = customerRepo.findById(id).orElseThrow(() -> notFound("Customer"));
        if (data.get("name") != null && !data.get("name").isBlank()) c.setName(data.get("name").trim());
        if (data.get("phone") != null && data.get("phone").matches("\\d{10}")) c.setPhone(data.get("phone"));
        if (data.get("email") != null && !data.get("email").isBlank()) c.setEmail(data.get("email").trim());
        return customerRepo.save(c);
    }

    @DeleteMapping("/customers/{id}")
    public Map<String, String> deleteCustomer(@PathVariable Long id) {
        if (!customerRepo.existsById(id)) throw notFound("Customer");
        customerRepo.deleteById(id);
        return Map.of("message", "Customer deleted");
    }

    // ===================== 3. SHOPS =====================
    @GetMapping("/shops")
    public List<Shop> getShops() {
        return shopRepo.findAll();
    }

    @PostMapping("/shops")
    public Shop addShop(@RequestBody ShopRequest req) {
        requireText(req.shopCode(), "Shop code");
        requireText(req.name(), "Shop name");
        if (req.areaId() == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Area is required");
        Shop shop = new Shop();
        shop.setShopCode(req.shopCode().trim());
        shop.setName(req.name().trim());
        shop.setArea(areaRepo.findById(req.areaId()).orElseThrow(() -> notFound("Area")));
        shop.setStatus("OPEN");
        return shopRepo.save(shop);
    }

    @PutMapping("/shops/{id}")
    public Shop updateShop(@PathVariable Long id, @RequestBody ShopRequest req) {
        Shop shop = shopRepo.findById(id).orElseThrow(() -> notFound("Shop"));
        requireText(req.name(), "Shop name");
        shop.setName(req.name().trim());
        if (req.shopCode() != null && !req.shopCode().isBlank()) shop.setShopCode(req.shopCode().trim());
        if (req.areaId() != null) {
            shop.setArea(areaRepo.findById(req.areaId()).orElseThrow(() -> notFound("Area")));
        }
        return shopRepo.save(shop);
    }

    // ===================== 4. SHOP STATUS =====================
    @PutMapping("/shops/{id}/status")
    public Shop updateStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        Shop shop = shopRepo.findById(id).orElseThrow(() -> notFound("Shop"));
        String status = req.status() == null ? "" : req.status().toUpperCase();
        if (!status.equals("OPEN") && !status.equals("CLOSED")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be OPEN or CLOSED");
        }
        shop.setStatus(status);
        return shopRepo.save(shop);
    }

    // ===================== 5. STOCK =====================
    @GetMapping("/stock")
    public List<Stock> getStock(@RequestParam Long shopId) {
        return stockRepo.findByShopId(shopId);
    }

    @PutMapping("/stock/{shopId}/{itemId}")
    public Stock updateStock(@PathVariable Long shopId, @PathVariable Long itemId,
                             @RequestBody StockRequest req) {
        if (req.quantity() < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity cannot be negative");
        Shop shop = shopRepo.findById(shopId).orElseThrow(() -> notFound("Shop"));
        RationItem item = itemRepo.findById(itemId).orElseThrow(() -> notFound("Item"));
        Stock stock = stockRepo.findByShopIdAndItemId(shopId, itemId).orElseGet(() -> {
            Stock s = new Stock();
            s.setShop(shop);
            s.setItem(item);
            return s;
        });
        stock.setQuantity(req.quantity());
        stock.setUpdatedAt(LocalDateTime.now());
        return stockRepo.save(stock);
    }

    // ===================== 6. RATION CARDS =====================
    @GetMapping("/ration-cards")
    public List<RationCard> getCards() {
        return cardRepo.findAll();
    }

    @PostMapping("/ration-cards")
    public RationCard addCard(@RequestBody RationCardRequest req) {
        requireText(req.cardNumber(), "Card number");
        if (req.cardType() == null || !List.of("PHH", "AAY", "NPHH").contains(req.cardType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Card type must be PHH, AAY or NPHH");
        }
        if (req.familyMembers() < 1) throw new ApiException(HttpStatus.BAD_REQUEST, "Family members must be 1 or more");
        if (req.shopId() == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Shop is required");
        RationCard card = new RationCard();
        card.setCardNumber(req.cardNumber().trim());
        card.setCardType(req.cardType());
        card.setFamilyMembers(req.familyMembers());
        card.setAddress(req.address());
        card.setShop(shopRepo.findById(req.shopId()).orElseThrow(() -> notFound("Shop")));
        return cardRepo.save(card);
    }

    @GetMapping("/ration-cards/{cardNumber}/entitlement")
    public List<EntitlementView> cardEntitlement(@PathVariable String cardNumber) {
        RationCard card = cardRepo.findByCardNumber(cardNumber)
                .orElseThrow(() -> notFound("Ration card"));
        return distributionService.getEntitlementSummary(card);
    }

    // ===================== 7. DISTRIBUTION =====================
    @GetMapping("/distributions")
    public List<Distribution> getDistributions(@RequestParam(required = false) String cardNo,
                                               @RequestParam(required = false) Integer month,
                                               @RequestParam(required = false) Integer year) {
        if (cardNo != null && cardNo.isBlank()) cardNo = null;
        return distributionRepo.search(cardNo, month, year);
    }

    @PostMapping("/distributions")
    public Distribution distribute(@Valid @RequestBody DistributionRequest req) {
        return distributionService.distribute(req);
    }
}
