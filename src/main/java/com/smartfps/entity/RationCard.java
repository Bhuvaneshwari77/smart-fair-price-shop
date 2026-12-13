package com.smartfps.entity;

import jakarta.persistence.*;

@Entity
public class RationCard {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String cardNumber;
    private String cardType;      // PHH, AAY or NPHH
    private int familyMembers;
    private String address;
    @ManyToOne(optional = false)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }
    public int getFamilyMembers() { return familyMembers; }
    public void setFamilyMembers(int familyMembers) { this.familyMembers = familyMembers; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Shop getShop() { return shop; }
    public void setShop(Shop shop) { this.shop = shop; }
}
