package com.smartfps.dto;

import jakarta.validation.constraints.*;

public record DistributionRequest(
        @NotBlank(message = "Card number is required") String cardNumber,
        @NotNull(message = "Shop is required") Long shopId,
        @NotNull(message = "Item is required") Long itemId,
        @Positive(message = "Quantity must be greater than 0") double quantity) { }
