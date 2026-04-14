package com.example.bestpractices.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String id;
    private List<Product> products;
    private String userEmail;
    private String discountCode;
    private BigDecimal total;
    private BigDecimal discountApplied;
    private Instant createdAt;
    private Status status;

    public enum Status {
        CREATED, PAID, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }
}
