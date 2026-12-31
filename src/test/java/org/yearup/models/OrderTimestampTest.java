package org.yearup.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTimestampTest {

    private Order createOrder() {
        Profile profile = new Profile();
        return new Order(profile);
    }

    @Test
    void checkoutTimestampMatchesDatabasePrecision() {

        Order order = createOrder();

        assertNotNull(order.getDate());
        assertEquals(0, order.getDate().getNano());
    }

    @Test
    void initialStatusTimestampMatchesCheckoutTimestamp() {

        Order order = createOrder();

        assertEquals(
                order.getDate(),
                order.getStatusUpdatedAt()
        );

        assertEquals(
                0,
                order.getStatusUpdatedAt().getNano()
        );
    }

    @Test
    void statusUpdateTimestampMatchesDatabasePrecision() {

        Order order = createOrder();

        order.updateStatus(OrderStatus.ACCEPTED, 2);

        assertEquals(
                OrderStatus.ACCEPTED,
                order.getStatus()
        );

        assertEquals(
                0,
                order.getStatusUpdatedAt().getNano()
        );

        assertEquals(
                Integer.valueOf(2),
                order.getStatusUpdatedBy()
        );
    }

    @Test
    void allStatusTransitionsPreserveTimestampPrecision() {

        Order order = createOrder();

        OrderStatus[] transitions = {
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.READY,
                OrderStatus.COMPLETED
        };

        for (OrderStatus next : transitions) {

            var previous = order.getStatusUpdatedAt();

            order.updateStatus(next, 2);

            assertEquals(next, order.getStatus());

            assertEquals(
                    0,
                    order.getStatusUpdatedAt().getNano()
            );

            assertFalse(
                    order.getStatusUpdatedAt()
                            .isBefore(previous)
            );
        }
    }
}