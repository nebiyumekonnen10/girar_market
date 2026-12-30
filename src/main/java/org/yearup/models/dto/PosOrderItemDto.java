package org.yearup.models.dto;

import java.math.BigDecimal;

public record PosOrderItemDto(
        int productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        String customization
) {
    public PosOrderItemDto(
            int productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {

        this(productId, productName, quantity,
                unitPrice, lineTotal, null);
    }
}