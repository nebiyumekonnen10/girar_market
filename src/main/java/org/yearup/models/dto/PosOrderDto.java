package org.yearup.models.dto;

import org.yearup.models.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PosOrderDto(
        int orderId,
        int customerId,
        String customerName,
        LocalDateTime date,
        String address,
        String city,
        String state,
        String zip,
        BigDecimal subtotal,
        BigDecimal shippingAmount,
        BigDecimal total,
        List<PosOrderItemDto> items,
        OrderStatus status,
        LocalDateTime statusUpdatedAt,
        Integer statusUpdatedBy
) {
}
