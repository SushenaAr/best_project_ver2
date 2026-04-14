package com.example.bestpractices.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class UserResponse {
    String email;
    String name;
    boolean isVip;
    Integer totalOrders;
    BigDecimal totalSpent;
    Instant registeredAt;
}
