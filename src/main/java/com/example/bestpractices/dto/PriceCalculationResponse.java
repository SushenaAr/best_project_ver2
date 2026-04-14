package com.example.bestpractices.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class PriceCalculationResponse {
    BigDecimal originalPrice;
    BigDecimal finalPrice;
    BigDecimal discount;
    Integer quantity;
    Instant calculatedAt;
    String currency;
}
