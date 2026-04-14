package com.example.bestpractices.napper;

import com.example.bestpractices.dto.ProductResponse;
import com.example.bestpractices.model.Product;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductToDto {
    public ProductResponse.ProductDto mapProductToProductDto(Product product) {
        return ProductResponse.ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .category(product.getCategory().name())
                .inStock(product.isInStock())
                .rating(product.getRating())
                .build();
    }
    public ProductResponse map(List<Product> products) {
        List<ProductResponse.ProductDto> dtos = products.stream()
                .map(this::mapProductToProductDto)
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .data(dtos)
                .count(dtos.size())
                .build();
    }
}
