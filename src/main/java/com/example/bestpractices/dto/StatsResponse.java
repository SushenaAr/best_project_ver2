package com.example.bestpractices.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Value
@Builder
public class StatsResponse {
    StatsData stats;
    Instant timestamp;

    @Value
    @Builder
    public static class StatsData {
        long totalOrders;
        long totalUsers;
        long totalProducts;
        BigDecimal totalRevenue;
        Map<String, Long> ordersByStatus;
        Map<String, BigDecimal> revenueByCategory;
    }
}
