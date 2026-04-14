package com.example.bestpractices.dto;


import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Value
@Builder
public class OrderResponse {
    String orderId;
    String status;
    String message;
    OrderDetails details;
    Instant timestamp;

    @Value
    @Builder
    public static class OrderDetails {
        List<String> products;
        BigDecimal subtotal;
        BigDecimal discount;
        BigDecimal total;
        Integer itemsCount;
    }
}
