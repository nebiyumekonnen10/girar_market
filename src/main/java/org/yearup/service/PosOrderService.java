package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.OrderStatus;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.dto.PosOrderDto;
import org.yearup.models.dto.PosOrderItemDto;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PosOrderService {

    private final OrderRepository orders;
    private final OrderLineItemRepository lines;
    private final ProductService products;
    private final ProfileService profiles;

    public PosOrderService(
            OrderRepository orders,
            OrderLineItemRepository lines,
            ProductService products,
            ProfileService profiles) {

        this.orders = orders;
        this.lines = lines;
        this.products = products;
        this.profiles = profiles;
    }

    public List<PosOrderDto> getAllOrders() {

        return orders.findAll()
                .stream()
                .sorted((first, second) ->
                        Integer.compare(
                                second.getOrderId(),
                                first.getOrderId()))
                .map(this::toDto)
                .toList();
    }

    public Optional<PosOrderDto> getOrder(int orderId) {

        return orders.findById(orderId)
                .map(this::toDto);
    }

    @Transactional
    public Optional<PosOrderDto> updateStatus(
            int orderId,
            OrderStatus next,
            int employeeId) {

        Optional<Order> result =
                orders.findByIdForUpdate(orderId);

        if (result.isEmpty()) {
            return Optional.empty();
        }

        Order order = result.get();

        if (!order.getStatus().canTransitionTo(next)) {
            throw new StatusConflictException(
                    "Cannot change order status from "
                            + order.getStatus()
                            + " to " + next);
        }

        order.updateStatus(next, employeeId);

        return Optional.of(toDto(order));
    }

    private PosOrderDto toDto(Order order) {

        Profile profile = profiles.getByUserId(
                order.getUserId());

        String customerName = "Customer #" + order.getUserId();

        if (profile != null) {

            String name = (
                    safeText(profile.getFirstName()) + " "
                    + safeText(profile.getLastName())
            ).trim();

            if (!name.isBlank()) {
                customerName = name;
            }
        }

        List<PosOrderItemDto> items = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderLineItem line :
                lines.findByOrderIdOrderByOrderLineItemIdAsc(
                        order.getOrderId())) {

            Product product = products.getById(
                    line.getProductId());

            String productName = product == null
                    ? "Product #" + line.getProductId()
                    : product.getName();

            // Preserve the price recorded at checkout.
            BigDecimal lineTotal = line.getSalesPrice()
                    .multiply(BigDecimal.valueOf(
                            line.getQuantity()));

            subtotal = subtotal.add(lineTotal);

            items.add(new PosOrderItemDto(
                    line.getProductId(),
                    productName,
                    line.getQuantity(),
                    line.getSalesPrice(),
                    lineTotal,
                    line.getCustomization()
            ));
        }

        BigDecimal total = subtotal.add(
                order.getShippingAmount());

        return new PosOrderDto(
                order.getOrderId(),
                order.getUserId(),
                customerName,
                order.getDate(),
                order.getAddress(),
                order.getCity(),
                order.getState(),
                order.getZip(),
                subtotal,
                order.getShippingAmount(),
                total,
                List.copyOf(items),
                order.getStatus(),
                order.getStatusUpdatedAt(),
                order.getStatusUpdatedBy()
        );
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    public static class StatusConflictException
            extends RuntimeException {

        public StatusConflictException(String message) {
            super(message);
        }
    }
}
