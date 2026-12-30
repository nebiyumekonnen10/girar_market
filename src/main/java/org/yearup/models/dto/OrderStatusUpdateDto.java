package org.yearup.models.dto;

import jakarta.validation.constraints.NotNull;
import org.yearup.models.OrderStatus;

public record OrderStatusUpdateDto(

        @NotNull(message = "Order status is required.")
        OrderStatus status
) {
}
