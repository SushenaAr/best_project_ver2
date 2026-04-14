package com.example.bestpractices.service;

import com.example.bestpractices.napper.ProductToDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.dto.*;
import com.example.bestpractices.model.Order;
import com.example.bestpractices.model.Product;
import com.example.bestpractices.model.User;
import com.example.bestpractices.repository.InMemoryShopRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final InMemoryShopRepository repository;
    private final DiscountService discountService;
    private final OrderService orderService;
    private final UserService userService;

    private final ProductToDto productToDto;

    @Override
    public ProductResponse getAllProducts() {
        log.debug("Fetching all products");
        List<Product> products = repository.findAllProducts();
        return productToDto.map(products);
    }

    @Override
    public ProductResponse searchProducts(String query) {
        log.debug("Searching products with query: {}", query);
        List<Product> products = repository.searchProductsByName(query);
        return productToDto.map(products);
    }

    @Override
    public ProductResponse getProductsByCategory(String category) {
        log.debug("Getting products by category: {}", category);
        try {
            Product.Category cat = Product.Category.valueOf(category.toUpperCase());
            List<Product> products = repository.findProductsByCategory(cat);
            return productToDto.map(products);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid category: {}", category);
            return ProductResponse.builder()
                    .data(List.of())
                    .count(0)
                    .timestamp(Instant.now())
                    .build();
        }
    }

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for user: {}", request.getUserEmail());

        // Валидация
        validateOrderRequest(request);

        // Получение продуктов
        List<Product> products = repository.findProductsByIds(request.getProductIds());
        if (products.isEmpty()) {
            throw new IllegalArgumentException("No valid products found");
        }

        // Расчет стоимости
        BigDecimal subtotal = calculateSubtotal(products);
        BigDecimal discount = discountService.calculateDiscount(
                subtotal,
                request.getDiscountCode(),
                request.getUserEmail()
        );
        BigDecimal total = subtotal.subtract(discount);

        // Создание заказа
        Order order = orderService.createOrder(products, request, subtotal, discount, total);
        repository.saveOrder(order);

        // Обновление пользователя
        User user = userService.getOrCreateUser(request.getUserEmail());
        user.getOrderIds().add(order.getId());
        repository.saveUser(user);

        // Формирование ответа
        return OrderResponse.builder()
                .orderId(order.getId())
                .status("SUCCESS")
                .message("Order created successfully")
                .details(OrderResponse.OrderDetails.builder()
                        .products(products.stream()
                                .map(Product::getName)
                                .collect(Collectors.toList()))
                        .subtotal(subtotal)
                        .discount(discount)
                        .total(total)
                        .itemsCount(products.size())
                        .build())
                .timestamp(Instant.now())
                .build();
    }

    @Override
    public PriceCalculationResponse calculatePrice(double price, int quantity, String discountCode) {
        log.debug("Calculating price - price: {}, quantity: {}, discount: {}",
                price, quantity, discountCode);

        validatePriceParams(price, quantity);

        BigDecimal originalPrice = BigDecimal.valueOf(price)
                .multiply(BigDecimal.valueOf(quantity));

        BigDecimal discount = discountService.calculateDiscount(
                originalPrice,
                discountCode,
                null
        );

        BigDecimal finalPrice = originalPrice.subtract(discount)
                .setScale(2, RoundingMode.HALF_UP);

        return PriceCalculationResponse.builder()
                .originalPrice(originalPrice)
                .finalPrice(finalPrice)
                .discount(discount.setScale(2, RoundingMode.HALF_UP))
                .quantity(quantity)
                .calculatedAt(Instant.now())
                .currency("RUB")
                .build();
    }

    @Override
    public OrderResponse getOrder(String orderId) {
        log.debug("Getting order: {}", orderId);

        Order order = repository.findOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        return mapToOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders(String userEmail) {
        log.debug("Getting orders for user: {}", userEmail);

        List<Order> orders = repository.findOrdersByUserEmail(userEmail);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserInfo(String userEmail) {
        log.debug("Getting user info: {}", userEmail);

        User user = repository.findUserByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        List<Order> userOrders = repository.findOrdersByUserEmail(userEmail);
        BigDecimal totalSpent = userOrders.stream()
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return UserResponse.builder()
                .email(user.getEmail())
                .name(user.getName())
                .isVip(user.isVip())
                .totalOrders(userOrders.size())
                .totalSpent(totalSpent)
                .registeredAt(user.getRegisteredAt())
                .build();
    }

    @Override
    public StatsResponse getStats() {
        log.debug("Getting shop statistics");

        Map<String, Object> stats = repository.getDetailedStats();

        return StatsResponse.builder()
                .stats(StatsResponse.StatsData.builder()
                        .totalOrders((Long) stats.get("totalOrders"))
                        .totalUsers((Long) stats.get("totalUsers"))
                        .totalProducts((Long) stats.get("totalProducts"))
                        .totalRevenue((BigDecimal) stats.get("totalRevenue"))
                        .ordersByStatus((Map<String, Long>) stats.get("ordersByStatus"))
                        .revenueByCategory((Map<String, BigDecimal>) stats.get("revenueByCategory"))
                        .build())
                .timestamp(Instant.now())
                .build();
    }

    private OrderResponse mapToOrderResponse(Order order) {
        BigDecimal subtotal = order.getTotal().add(order.getDiscountApplied());

        return OrderResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus().name())
                .message("Order " + order.getStatus().name().toLowerCase())
                .details(OrderResponse.OrderDetails.builder()
                        .products(order.getProducts().stream()
                                .map(Product::getName)
                                .collect(Collectors.toList()))
                        .subtotal(subtotal)
                        .discount(order.getDiscountApplied())
                        .total(order.getTotal())
                        .itemsCount(order.getProducts().size())
                        .build())
                .timestamp(order.getCreatedAt())
                .build();
    }

    private void validateOrderRequest(OrderRequest request) {
        if (request == null || request.getProductIds() == null || request.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }

        if (request.getUserEmail() == null || !request.getUserEmail().contains("@")) {
            throw new IllegalArgumentException("Valid user email is required");
        }
    }

    private void validatePriceParams(double price, int quantity) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    private BigDecimal calculateSubtotal(List<Product> products) {
        return products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}