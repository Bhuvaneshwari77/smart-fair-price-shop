package com.smartfps.config;

import com.smartfps.entity.*;
import com.smartfps.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Runs once when the app starts and inserts SAMPLE data if the database is empty.
 * Default admin  -> username: admin     password: admin123
 * Sample customer-> email: ravi@example.com  password: ravi123
 */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired private AdminRepository adminRepo;
    @Autowired private DistrictRepository districtRepo;
    @Autowired private TalukRepository talukRepo;
    @Autowired private AreaRepository areaRepo;
    @Autowired private ShopRepository shopRepo;
    @Autowired private RationItemRepository itemRepo;
    @Autowired private EntitlementRepository entitlementRepo;
    @Autowired private StockRepository stockRepo;
    @Autowired private RationCardRepository cardRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (adminRepo.count() > 0) {
            return; // data already there
        }

        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(encoder.encode("admin123"));
        adminRepo.save(admin);

        // ----- Locations -----
        District thanjavur = districtRepo.save(new District("Thanjavur"));
        District trichy = districtRepo.save(new District("Tiruchirappalli"));

        Taluk tTanj = talukRepo.save(new Taluk("Thanjavur", thanjavur));
        Taluk tPapa = talukRepo.save(new Taluk("Papanasam", thanjavur));
        Taluk tSri = talukRepo.save(new Taluk("Srirangam", trichy));

        Area aMedical = areaRepo.save(new Area("Medical College Road", tTanj));
        Area aVallam = areaRepo.save(new Area("Vallam", tTanj));
        Area aPapaTown = areaRepo.save(new Area("Papanasam Town", tPapa));
        Area aSrirangam = areaRepo.save(new Area("Srirangam Town", tSri));

        // ----- Shops -----
        Shop s1 = newShop("FPS001", "Medical College Road Fair Price Shop", aMedical, "OPEN");
        Shop s2 = newShop("FPS002", "Vallam Fair Price Shop", aVallam, "OPEN");
        Shop s3 = newShop("FPS003", "Papanasam Fair Price Shop", aPapaTown, "CLOSED");
        Shop s4 = newShop("FPS004", "Srirangam Fair Price Shop", aSrirangam, "OPEN");

        // ----- Items (sample prices) -----
        RationItem rice = itemRepo.save(new RationItem("Rice", "kg", 0));
        RationItem sugar = itemRepo.save(new RationItem("Sugar", "kg", 25));
        RationItem dal = itemRepo.save(new RationItem("Toor Dal", "kg", 30));
        RationItem oil = itemRepo.save(new RationItem("Palm Oil", "litre", 25));

        // ----- Monthly entitlement per card type (sample values) -----
        entitlementRepo.save(new Entitlement("PHH", rice, 5, true));   // 5 kg per family member
        entitlementRepo.save(new Entitlement("PHH", sugar, 2, false)); // 2 kg per card
        entitlementRepo.save(new Entitlement("PHH", dal, 1, false));
        entitlementRepo.save(new Entitlement("PHH", oil, 1, false));
        entitlementRepo.save(new Entitlement("AAY", rice, 35, false)); // 35 kg per card
        entitlementRepo.save(new Entitlement("AAY", sugar, 2, false));
        entitlementRepo.save(new Entitlement("AAY", dal, 1, false));
        entitlementRepo.save(new Entitlement("AAY", oil, 1, false));
        entitlementRepo.save(new Entitlement("NPHH", sugar, 3, false));

        // ----- Stock for every shop -----
        for (Shop shop : new Shop[]{s1, s2, s3, s4}) {
            addStock(shop, rice, 1000);
            addStock(shop, sugar, 200);
            addStock(shop, dal, 150);
            addStock(shop, oil, 150);
        }

        // ----- Ration cards -----
        RationCard c1 = newCard("TN-PHH-0001", "PHH", 4, "12, Gandhi Nagar, Thanjavur", s1);
        newCard("TN-AAY-0002", "AAY", 3, "5, Anna Street, Vallam", s2);
        newCard("TN-NPHH-0003", "NPHH", 2, "8, Temple Road, Srirangam", s4);

        // ----- Sample customer linked to card 1 -----
        Customer ravi = new Customer();
        ravi.setName("Ravi Kumar");
        ravi.setPhone("9876543210");
        ravi.setEmail("ravi@example.com");
        ravi.setPassword(encoder.encode("ravi123"));
        ravi.setRationCard(c1);
        customerRepo.save(ravi);

        System.out.println(">>> Sample data created. Admin login: admin / admin123");
    }

    private Shop newShop(String code, String name, Area area, String status) {
        Shop s = new Shop();
        s.setShopCode(code);
        s.setName(name);
        s.setArea(area);
        s.setStatus(status);
        return shopRepo.save(s);
    }

    private void addStock(Shop shop, RationItem item, double qty) {
        Stock st = new Stock();
        st.setShop(shop);
        st.setItem(item);
        st.setQuantity(qty);
        st.setUpdatedAt(LocalDateTime.now());
        stockRepo.save(st);
    }

    private RationCard newCard(String no, String type, int members, String address, Shop shop) {
        RationCard c = new RationCard();
        c.setCardNumber(no);
        c.setCardType(type);
        c.setFamilyMembers(members);
        c.setAddress(address);
        c.setShop(shop);
        return cardRepo.save(c);
    }
}
