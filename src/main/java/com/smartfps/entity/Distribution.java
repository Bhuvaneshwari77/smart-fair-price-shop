package com.smartfps.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One record = one item given to one ration card on one day. */
@Entity
public class Distribution {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "ration_card_id")
    private RationCard rationCard;
    @ManyToOne(optional = false)
    @JoinColumn(name = "shop_id")
    private Shop shop;
    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id")
    private RationItem item;
    private double quantity;
    private int distMonth;
    private int distYear;
    private LocalDateTime distributedOn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public RationCard getRationCard() { return rationCard; }
    public void setRationCard(RationCard rationCard) { this.rationCard = rationCard; }
    public Shop getShop() { return shop; }
    public void setShop(Shop shop) { this.shop = shop; }
    public RationItem getItem() { return item; }
    public void setItem(RationItem item) { this.item = item; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public int getDistMonth() { return distMonth; }
    public void setDistMonth(int distMonth) { this.distMonth = distMonth; }
    public int getDistYear() { return distYear; }
    public void setDistYear(int distYear) { this.distYear = distYear; }
    public LocalDateTime getDistributedOn() { return distributedOn; }
    public void setDistributedOn(LocalDateTime distributedOn) { this.distributedOn = distributedOn; }
}
