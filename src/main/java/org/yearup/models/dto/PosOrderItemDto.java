package org.yearup.models.dto;

import java.math.BigDecimal;

public record PosOrderItemDto(
        int productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
