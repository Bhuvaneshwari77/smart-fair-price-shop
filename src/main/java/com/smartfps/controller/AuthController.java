package com.smartfps.controller;

import com.smartfps.dto.LoginRequest;
import com.smartfps.dto.RegisterRequest;
import com.smartfps.entity.*;
import com.smartfps.exception.ApiException;
import com.smartfps.repository.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Login, register and logout. Login is remembered in the HTTP session. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AdminRepository adminRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private RationCardRepository cardRepo;
    @Autowired private BCryptPasswordEncoder encoder;

    @PostMapping("/admin/login")
    public Map<String, Object> adminLogin(@Valid @RequestBody LoginRequest req, HttpSession session) {
        Admin admin = adminRepo.findByUsername(req.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!encoder.matches(req.password(), admin.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        session.setAttribute("role", "ADMIN");
        session.setAttribute("userId", admin.getId());
        return Map.of("message", "Login successful", "role", "ADMIN", "name", admin.getUsername());
    }

    @PostMapping("/customer/register")
    public Map<String, String> register(@Valid @RequestBody RegisterRequest req) {
        RationCard card = cardRepo.findByCardNumber(req.cardNumber().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ration card number not found"));
        if (customerRepo.existsByRationCardId(card.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "This ration card is already linked to an account");
        }
        if (customerRepo.existsByEmail(req.email().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        Customer c = new Customer();
        c.setName(req.name().trim());
        c.setPhone(req.phone());
        c.setEmail(req.email().trim());
        c.setPassword(encoder.encode(req.password()));
        c.setRationCard(card);
        customerRepo.save(c);
        return Map.of("message", "Registration successful. Please login.");
    }

    @PostMapping("/customer/login")
    public Map<String, Object> customerLogin(@Valid @RequestBody LoginRequest req, HttpSession session) {
        Customer c = customerRepo.findByEmail(req.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(req.password(), c.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        session.setAttribute("role", "CUSTOMER");
        session.setAttribute("userId", c.getId());
        return Map.of("message", "Login successful", "role", "CUSTOMER", "name", c.getName());
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out");
    }
}
