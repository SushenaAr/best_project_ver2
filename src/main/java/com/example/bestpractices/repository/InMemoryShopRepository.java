package com.example.bestpractices.repository;

import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.model.Order;
import com.example.bestpractices.model.Product;
import com.example.bestpractices.model.User;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class InMemoryShopRepository {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final AtomicLong productIdGenerator = new AtomicLong(1);
    private final AtomicLong orderCounter = new AtomicLong(1);

    public InMemoryShopRepository() {
        initializeTestData();
    }

    private void initializeTestData() {
        // Инициализация тестовых продуктов
        saveProduct(Product.builder()
                .id(productIdGenerator.getAndIncrement())
                .name("Ноутбук")
                .price(new BigDecimal("75000"))
                .category(Product.Category.ELECTRONICS)
                .inStock(true)
                .rating(4.5)
                .build());

        saveProduct(Product.builder()
                .id(productIdGenerator.getAndIncrement())
                .name("Мышь")
                .price(new BigDecimal("2500"))
                .category(Product.Category.ELECTRONICS)
                .inStock(true)
                .rating(4.2)
                .build());

        saveProduct(Product.builder()
                .id(productIdGenerator.getAndIncrement())
                .name("Книга Java")
                .price(new BigDecimal("1500"))
                .category(Product.Category.BOOKS)
                .inStock(true)
                .rating(4.8)
                .build());

        saveProduct(Product.builder()
                .id(productIdGenerator.getAndIncrement())
                .name("Кофе")
                .price(new BigDecimal("500"))
                .category(Product.Category.FOOD)
                .inStock(false)
                .rating(4.0)
                .build());

        // Тестовый пользователь
        saveUser(User.builder()
                .email("vip@example.com")
                .name("VIP User")
                .isVip(true)
                .registeredAt(Instant.now())
                .build());

        saveUser(User.builder()
                .email("user@example.com")
                .name("Regular User")
                .isVip(false)
                .registeredAt(Instant.now())
                .build());
    }

    // Product methods
    public List<Product> findAllProducts() {
        return new ArrayList<>(products.values());
    }

    public Optional<Product> findProductById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findProductsByIds(List<Long> ids) {
        return ids.stream()
                .map(products::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<Product> searchProductsByName(String query) {
        String lowerQuery = query.toLowerCase();
        return products.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    public List<Product> findProductsByCategory(Product.Category category) {
        return products.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    public void saveProduct(Product product) {
        if (product.getId() == null) {
            product.setId(productIdGenerator.getAndIncrement());
        }
        products.put(product.getId(), product);
        log.debug("Saved product: {}", product.getName());
    }

    // Order methods
    public Optional<Order> findOrderById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAllOrders() {
        return new ArrayList<>(orders.values());
    }

    public List<Order> findOrdersByUserEmail(String userEmail) {
        return orders.values().stream()
                .filter(o -> o.getUserEmail().equals(userEmail))
                .collect(Collectors.toList());
    }

    public List<Order> findOrdersByStatus(Order.Status status) {
        return orders.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Order saveOrder(Order order) {
        if (order.getId() == null) {
            order.setId("ORD-" + orderCounter.getAndIncrement());
        }
        orders.put(order.getId(), order);
        log.info("Saved order: {} for user: {}", order.getId(), order.getUserEmail());
        return order;
    }

    // User methods
    public Optional<User> findUserByEmail(String email) {
        return Optional.ofNullable(users.get(email.toLowerCase()));
    }

    public List<User> findAllUsers() {
        return new ArrayList<>(users.values());
    }

    public User saveUser(User user) {
        user.setEmail(user.getEmail().toLowerCase());
        users.put(user.getEmail(), user);
        log.debug("Saved user: {}", user.getEmail());
        return user;
    }

    public User findOrCreateUser(String email, String name) {
        return findUserByEmail(email)
                .orElseGet(() -> saveUser(User.builder()
                        .email(email)
                        .name(name)
                        .isVip(false)
                        .registeredAt(Instant.now())
                        .build()));
    }

    // Stats methods
    public long getTotalOrdersCount() {
        return orders.size();
    }

    public long getTotalUsersCount() {
        return users.size();
    }

    public long getTotalProductsCount() {
        return products.size();
    }

    public BigDecimal getTotalRevenue() {
        return orders.values().stream()
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, Long> getOrdersByStatus() {
        return orders.values().stream()
                .collect(Collectors.groupingBy(
                        o -> o.getStatus().name(),
                        Collectors.counting()
                ));
    }

    public Map<String, BigDecimal> getRevenueByCategory() {
        return orders.values().stream()
                .flatMap(order -> order.getProducts().stream())
                .collect(Collectors.groupingBy(
                        p -> p.getCategory().name(),
                        Collectors.mapping(
                                Product::getPrice,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));
    }

    public Map<String, Object> getDetailedStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", getTotalOrdersCount());
        stats.put("totalUsers", getTotalUsersCount());
        stats.put("totalProducts", getTotalProductsCount());
        stats.put("totalRevenue", getTotalRevenue());
        stats.put("ordersByStatus", getOrdersByStatus());
        stats.put("revenueByCategory", getRevenueByCategory());
        stats.put("recentOrders", findRecentOrders(5));
        return stats;
    }

    public List<Order> findRecentOrders(int limit) {
        return orders.values().stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                .limit(limit)
                .collect(Collectors.toList());
    }
}