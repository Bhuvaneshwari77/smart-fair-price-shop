package com.smartfps.entity;

import jakarta.persistence.*;

@Entity
public class Shop {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String shopCode;
    @Column(nullable = false)
    private String name;
    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id")
    private Area area;
    private String status = "OPEN"; // OPEN or CLOSED

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getShopCode() { return shopCode; }
    public void setShopCode(String shopCode) { this.shopCode = shopCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Area getArea() { return area; }
    public void setArea(Area area) { this.area = area; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
