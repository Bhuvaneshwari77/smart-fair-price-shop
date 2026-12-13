package com.smartfps.dto;

/** One row of the "Entitled / Received / Remaining" table. */
public record EntitlementView(Long itemId, String itemName, String unit,
                              double entitled, double received, double remaining) { }
