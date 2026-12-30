package org.yearup.models.dto;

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
        List<PosOrderItemDto> items
) {
}
