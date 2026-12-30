package com.orderflow.order_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.UUID;

@ConfigurationProperties(prefix = "app.order")
public record OrderProperties(
        UUID customerId,
        BigDecimal placeholderUnitPrice
) {
}
