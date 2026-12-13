package com.smartfps.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Name is required") String name,
        @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits") String phone,
        @NotBlank(message = "Email is required") @Email(message = "Email is not valid") String email,
        @Size(min = 6, message = "Password must be at least 6 characters") String password,
        @NotBlank(message = "Ration card number is required") String cardNumber) { }
