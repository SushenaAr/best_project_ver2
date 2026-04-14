
package com.example.bestpractices.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DiscountService {

    private static final BigDecimal VIP_DISCOUNT = BigDecimal.valueOf(0.90);
    private static final BigDecimal DEFAULT_CODE_DISCOUNT = BigDecimal.valueOf(0.95);

    public BigDecimal calculateDiscount(BigDecimal amount, String discountCode, String userEmail) {
        BigDecimal discount = BigDecimal.ZERO;

        // Применяем скидку по коду
        if (discountCode != null && !discountCode.isEmpty()) {
            discount = discount.add(calculateCodeDiscount(amount, discountCode));
        }

        // Применяем VIP скидку
        if (isVipUser(userEmail)) {
            BigDecimal vipDiscount = amount.multiply(BigDecimal.ONE.subtract(VIP_DISCOUNT));
            discount = discount.add(vipDiscount);
        }

        return discount.min(amount);
    }

    private BigDecimal calculateCodeDiscount(BigDecimal amount, String code) {
        return switch (code.toUpperCase()) {
            case "DISCOUNT10" -> amount.multiply(BigDecimal.valueOf(0.10));
            case "DISCOUNT20" -> amount.multiply(BigDecimal.valueOf(0.20));
            case "SUMMER" -> amount.multiply(BigDecimal.valueOf(0.15));
            case "WELCOME" -> amount.multiply(BigDecimal.valueOf(0.10));
            default -> amount.multiply(BigDecimal.ONE.subtract(DEFAULT_CODE_DISCOUNT));
        };
    }

    private boolean isVipUser(String userEmail) {
        // В реальном приложении - проверка через UserService
        return userEmail != null && userEmail.toLowerCase().contains("vip");
    }
}
