package com.smartfps.entity;

import jakarta.persistence.*;

@Entity
public class RationItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String name;
    private String unit;          // kg, litre ...
    private double pricePerUnit;

    public RationItem() { }
    public RationItem(String name, String unit, double pricePerUnit) {
        this.name = name; this.unit = unit; this.pricePerUnit = pricePerUnit;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(double pricePerUnit) { this.pricePerUnit = pricePerUnit; }
}
