package com.smartfps.entity;

import jakarta.persistence.*;

/**
 * Monthly quantity allowed for a card type.
 * If perMember is true, quantity is multiplied by the family members of the card.
 */
@Entity
public class Entitlement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cardType;
    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id")
    private RationItem item;
    private double quantity;
    private boolean perMember;

    public Entitlement() { }
    public Entitlement(String cardType, RationItem item, double quantity, boolean perMember) {
        this.cardType = cardType; this.item = item; this.quantity = quantity; this.perMember = perMember;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }
    public RationItem getItem() { return item; }
    public void setItem(RationItem item) { this.item = item; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public boolean isPerMember() { return perMember; }
    public void setPerMember(boolean perMember) { this.perMember = perMember; }
}
