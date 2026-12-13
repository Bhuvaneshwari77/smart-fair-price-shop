package com.smartfps.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** How much of one item a shop currently has. One row per (shop, item). */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"shop_id", "item_id"}))
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "shop_id")
    private Shop shop;
    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id")
    private RationItem item;
    private double quantity;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Shop getShop() { return shop; }
    public void setShop(Shop shop) { this.shop = shop; }
    public RationItem getItem() { return item; }
    public void setItem(RationItem item) { this.item = item; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
