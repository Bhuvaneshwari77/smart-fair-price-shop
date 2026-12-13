package com.smartfps.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String phone;
    @Column(unique = true, nullable = false)
    private String email;
    @JsonIgnore // never send the password hash to the browser
    private String password;
    @ManyToOne(optional = false)
    @JoinColumn(name = "ration_card_id")
    private RationCard rationCard;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public RationCard getRationCard() { return rationCard; }
    public void setRationCard(RationCard rationCard) { this.rationCard = rationCard; }
}
