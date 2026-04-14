package com.example.bestpractices.service;

import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.dto.OrderRequest;
import com.example.bestpractices.model.Order;
import com.example.bestpractices.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
public class OrderService {

    public Order createOrder(List<Product> products,
                             OrderRequest request,
                             BigDecimal subtotal,
                             BigDecimal discount,
                             BigDecimal total) {

        return Order.builder()
                .products(products)
                .userEmail(request.getUserEmail())
                .discountCode(request.getDiscountCode())
                .total(total)
                .discountApplied(discount)
                .createdAt(Instant.now())
                .status(Order.Status.CREATED)
                .build();
    }

    public Order updateOrderStatus(Order order, Order.Status newStatus) {
        order.setStatus(newStatus);
        log.info("Order {} status updated to: {}", order.getId(), newStatus);
        return order;
    }
}