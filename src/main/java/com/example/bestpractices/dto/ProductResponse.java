package com.example.bestpractices.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ProductResponse {
    private List<ProductDto> data;
    private long count;
    private Instant timestamp;

    @Data
    @Builder
    public static class ProductDto {
        private Long id;
        private String name;
        private BigDecimal price;
        private String category;
        private boolean inStock;
        private double rating;
    }
}
