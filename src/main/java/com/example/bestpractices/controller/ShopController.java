package com.example.bestpractices.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.dto.*;
import com.example.bestpractices.service.ShopService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/shop")
@Slf4j
@Tag(name = "Shop API", description = "Endpoints for shop operations")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/products")
    @Operation(summary = "Get all products")
    public ResponseEntity<ProductResponse> getAllProducts() {
        log.info("GET /products");
        ProductResponse response = shopService.getAllProducts();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/products/search")
    @Operation(summary = "Search products by name")
    public ResponseEntity<ProductResponse> searchProducts(@RequestParam String query) {
        log.info("GET /products/search?query={}", query);
        ProductResponse response = shopService.searchProducts(query);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/products/category/{category}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<ProductResponse> getProductsByCategory(@PathVariable String category) {
        log.info("GET /products/category/{}", category);
        ProductResponse response = shopService.getProductsByCategory(category);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/orders")
    @Operation(summary = "Create new order")
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        log.info("POST /orders - user: {}", request.getUserEmail());
        OrderResponse response = shopService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        log.info("GET /orders/{}", orderId);
        OrderResponse response = shopService.getOrder(orderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userEmail}/orders")
    @Operation(summary = "Get user orders")
    public ResponseEntity<List<OrderResponse>> getUserOrders(@PathVariable String userEmail) {
        log.info("GET /users/{}/orders", userEmail);
        List<OrderResponse> responses = shopService.getUserOrders(userEmail);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/users/{userEmail}")
    @Operation(summary = "Get user information")
    public ResponseEntity<UserResponse> getUserInfo(@PathVariable String userEmail) {
        log.info("GET /users/{}", userEmail);
        UserResponse response = shopService.getUserInfo(userEmail);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/calculate")
    @Operation(summary = "Calculate price with discounts")
    public ResponseEntity<PriceCalculationResponse> calculatePrice(
            @RequestParam double price,
            @RequestParam int quantity,
            @RequestParam(required = false) String discountCode) {

        log.debug("GET /calculate - price: {}, quantity: {}, code: {}",
                price, quantity, discountCode);

        PriceCalculationResponse response = shopService.calculatePrice(price, quantity, discountCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get shop statistics")
    public ResponseEntity<StatsResponse> getStats() {
        log.info("GET /stats");
        StatsResponse response = shopService.getStats();
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("Validation error: {}", e.getMessage());

        ErrorResponse error = ErrorResponse.builder()
                .error("Validation Error")
                .message(e.getMessage())
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        log.error("Unexpected error", e);

        ErrorResponse error = ErrorResponse.builder()
                .error("Internal Server Error")
                .message("An unexpected error occurred")
                .timestamp(Instant.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}