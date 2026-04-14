package com.example.bestpractices.service;

import com.example.bestpractices.dto.*;

import java.util.List;

public interface ShopService {
    ProductResponse getAllProducts();
    ProductResponse searchProducts(String query);
    ProductResponse getProductsByCategory(String category);
    OrderResponse createOrder(OrderRequest request);
    PriceCalculationResponse calculatePrice(double price, int quantity, String discountCode);
    OrderResponse getOrder(String orderId);
    List<OrderResponse> getUserOrders(String userEmail);
    UserResponse getUserInfo(String userEmail);
    StatsResponse getStats();
}