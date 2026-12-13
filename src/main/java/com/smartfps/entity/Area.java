package com.smartfps.entity;

import jakarta.persistence.*;

@Entity
public class Area {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @ManyToOne(optional = false)
    @JoinColumn(name = "taluk_id")
    private Taluk taluk;

    public Area() { }
    public Area(String name, Taluk taluk) { this.name = name; this.taluk = taluk; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Taluk getTaluk() { return taluk; }
    public void setTaluk(Taluk taluk) { this.taluk = taluk; }
}
