package com.smartfps.dto;

import jakarta.validation.constraints.NotBlank;

/** For admin: username = admin username. For customer: username = email. */
public record LoginRequest(@NotBlank(message = "Username is required") String username,
                           @NotBlank(message = "Password is required") String password) { }
