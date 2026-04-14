package com.example.bestpractices.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.dto.*;
import com.example.bestpractices.service.ShopService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor // Автоматически создает конструктор для final полей
@RequestMapping("/api/v1/shop")
@Tag(name = "Shop API", description = "Управление товарами и заказами")
public class ShopController {

    private final ShopService shopService;

    @GetMapping("/products")
    @Operation(summary = "Получить все товары")
    public ProductResponse getAllProducts() {
        return shopService.getAllProducts();
    }

    @GetMapping("/products/search")
    @Operation(summary = "Поиск товаров по названию")
    public ProductResponse searchProducts(@RequestParam @NotBlank String query) {
        return shopService.searchProducts(query);
    }

    @GetMapping("/products/category/{category}")
    @Operation(summary = "Получить товары по категории")
    public ProductResponse getProductsByCategory(@PathVariable String category) {
        return shopService.getProductsByCategory(category);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать новый заказ")
    public OrderResponse createOrder(@RequestBody @Valid OrderRequest request) {
        log.info("Creating order for user: {}", request.getUserEmail());
        return shopService.createOrder(request);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Получить заказ по ID")
    public OrderResponse getOrder(@PathVariable String orderId) {
        return shopService.getOrder(orderId);
    }

    @GetMapping("/users/{userEmail}/orders")
    @Operation(summary = "Получить все заказы пользователя")
    public List<OrderResponse> getUserOrders(@PathVariable String userEmail) {
        return shopService.getUserOrders(userEmail);
    }

    @GetMapping("/users/{userEmail}")
    @Operation(summary = "Получить информацию о пользователе")
    public UserResponse getUserInfo(@PathVariable String userEmail) {
        return shopService.getUserInfo(userEmail);
    }

    @GetMapping("/calculate")
    @Operation(summary = "Расчет стоимости с учетом скидок")
    public PriceCalculationResponse calculatePrice(
            @RequestParam @Min(0) double price, // В идеале использовать BigDecimal
            @RequestParam @Min(1) int quantity,
            @RequestParam(required = false) String discountCode) {

        return shopService.calculatePrice(price, quantity, discountCode);
    }

    @GetMapping("/stats")
    @Operation(summary = "Получить статистику магазина")
    public StatsResponse getStats() {
        return shopService.getStats();
    }
}