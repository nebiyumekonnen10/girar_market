package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Order;
import org.yearup.models.OrderStatus;
import org.yearup.models.Profile;
import org.yearup.models.dto.PosOrderDto;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderStatusTest {

    private OrderRepository orders;
    private PosOrderService service;

    @BeforeEach
    void setUp() {

        orders = mock(OrderRepository.class);

        service = new PosOrderService(
                orders,
                mock(OrderLineItemRepository.class),
                mock(ProductService.class),
                mock(ProfileService.class)
        );
    }

    private Order createOrder() {

        Profile profile = new Profile();
        profile.setUserId(4);
        profile.setAddress("100 Sample Street");
        profile.setCity("Seattle");
        profile.setState("WA");
        profile.setZip("98101");

        return new Order(profile);
    }

    @Test
    void newOrderStartsWithNewStatus() {

        Order order = createOrder();

        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNotNull(order.getStatusUpdatedAt());
        assertEquals(order.getDate(),
                order.getStatusUpdatedAt());
        assertNull(order.getStatusUpdatedBy());
    }

    @Test
    void supportsCompleteOrderLifecycle() {

        Order order = createOrder();

        order.updateStatus(OrderStatus.ACCEPTED, 2);
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());

        order.updateStatus(OrderStatus.PREPARING, 2);
        assertEquals(OrderStatus.PREPARING, order.getStatus());

        order.updateStatus(OrderStatus.READY, 2);
        assertEquals(OrderStatus.READY, order.getStatus());

        order.updateStatus(OrderStatus.COMPLETED, 2);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void rejectsSkippingStatus() {

        Order order = createOrder();

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.COMPLETED, 2));

        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNull(order.getStatusUpdatedBy());
    }

    @Test
    void rejectsBackwardTransition() {

        Order order = createOrder();
        order.updateStatus(OrderStatus.ACCEPTED, 2);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.NEW, 2));

        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
    }

    @Test
    void rejectsRepeatedStatus() {

        Order order = createOrder();

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.NEW, 2));
    }

    @Test
    void completedOrderCannotBeReopened() {

        Order order = createOrder();

        order.updateStatus(OrderStatus.ACCEPTED, 2);
        order.updateStatus(OrderStatus.PREPARING, 2);
        order.updateStatus(OrderStatus.READY, 2);
        order.updateStatus(OrderStatus.COMPLETED, 2);

        assertThrows(IllegalStateException.class,
                () -> order.updateStatus(
                        OrderStatus.NEW, 2));

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void recordsEmployeeAndUpdateTimestamp() {

        Order order = createOrder();
        var originalTimestamp = order.getStatusUpdatedAt();

        order.updateStatus(OrderStatus.ACCEPTED, 2);

        assertEquals(2, order.getStatusUpdatedBy());

        assertFalse(order.getStatusUpdatedAt()
                .isBefore(originalTimestamp));
    }

    @Test
    void rejectsInvalidEmployeeId() {

        Order order = createOrder();

        assertThrows(IllegalArgumentException.class,
                () -> order.updateStatus(
                        OrderStatus.ACCEPTED, 0));

        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNull(order.getStatusUpdatedBy());
    }

    @Test
    void serviceUsesLockedOrderRetrieval() {

        Order order = createOrder();

        when(orders.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        PosOrderDto result = service.updateStatus(
                1, OrderStatus.ACCEPTED, 2)
                .orElseThrow();

        assertEquals(OrderStatus.ACCEPTED, result.status());
        assertEquals(2, result.statusUpdatedBy());
        assertNotNull(result.statusUpdatedAt());

        verify(orders).findByIdForUpdate(1);
        verify(orders, never()).findById(1);
    }

    @Test
    void serviceHandlesMissingAndConflictingOrders() {

        when(orders.findByIdForUpdate(999))
                .thenReturn(Optional.empty());

        assertTrue(service.updateStatus(
                999, OrderStatus.ACCEPTED, 2).isEmpty());

        Order order = createOrder();

        when(orders.findByIdForUpdate(1))
                .thenReturn(Optional.of(order));

        assertThrows(
                PosOrderService.StatusConflictException.class,
                () -> service.updateStatus(
                        1, OrderStatus.READY, 2));

        assertEquals(OrderStatus.NEW, order.getStatus());
        assertNull(order.getStatusUpdatedBy());
    }
}
