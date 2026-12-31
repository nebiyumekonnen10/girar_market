package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.dto.PosOrderDto;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PosOrderServiceTest {

    private OrderRepository orders;
    private OrderLineItemRepository lines;
    private ProductService products;
    private ProfileService profiles;
    private PosOrderService service;

    @BeforeEach
    void setUp() {
        orders = mock(OrderRepository.class);
        lines = mock(OrderLineItemRepository.class);
        products = mock(ProductService.class);
        profiles = mock(ProfileService.class);

        service = new PosOrderService(
                orders, lines, products, profiles);
    }

    @Test
    void returnsEmptyListWhenNoOrdersExist() {
        when(orders.findAll()).thenReturn(List.of());

        assertTrue(service.getAllOrders().isEmpty());
    }

    @Test
    void returnsNewestOrdersFirst() {
        Order first = createOrder(1);
        Order second = createOrder(2);

        when(orders.findAll())
                .thenReturn(List.of(first, second));

        List<PosOrderDto> result = service.getAllOrders();

        assertEquals(2, result.size());
        assertEquals(2, result.get(0).orderId());
        assertEquals(1, result.get(1).orderId());
    }

    @Test
    void returnsEmptyOptionalForMissingOrder() {
        when(orders.findById(999))
                .thenReturn(Optional.empty());

        assertTrue(service.getOrder(999).isEmpty());
    }

    @Test
    void usesOriginalSalesPriceInsteadOfCurrentPrice() {
        Order order = createOrder(3);

        Product purchasedProduct = new Product();
        purchasedProduct.setProductId(104);
        purchasedProduct.setName("Berbere");
        purchasedProduct.setPrice(new BigDecimal("8.99"));

        OrderLineItem line =
                new OrderLineItem(3, purchasedProduct, 2);

        Product currentProduct = new Product();
        currentProduct.setProductId(104);
        currentProduct.setName("Berbere");
        currentProduct.setPrice(new BigDecimal("12.99"));

        when(orders.findById(3))
                .thenReturn(Optional.of(order));

        when(lines.findByOrderIdOrderByOrderLineItemIdAsc(3))
                .thenReturn(List.of(line));

        when(products.getById(104))
                .thenReturn(currentProduct);

        PosOrderDto result =
                service.getOrder(3).orElseThrow();

        assertEquals(new BigDecimal("8.99"),
                result.items().get(0).unitPrice());

        assertEquals(new BigDecimal("17.98"),
                result.subtotal());

        assertEquals(new BigDecimal("17.98"),
                result.total());
    }

    @Test
    void includesCustomerNameAndShippingAmount() {
        Order order = createOrder(4);

        Profile profile = new Profile();
        profile.setFirstName("Sample");
        profile.setLastName("Customer");

        when(order.getShippingAmount())
                .thenReturn(new BigDecimal("5.00"));

        when(profiles.getByUserId(4))
                .thenReturn(profile);

        when(orders.findById(4))
                .thenReturn(Optional.of(order));

        PosOrderDto result =
                service.getOrder(4).orElseThrow();

        assertEquals("Sample Customer",
                result.customerName());

        assertEquals(new BigDecimal("5.00"),
                result.total());
    }

    @Test
    void handlesMissingCustomerProfile() {
        Order order = createOrder(5);

        when(orders.findById(5))
                .thenReturn(Optional.of(order));

        when(profiles.getByUserId(4))
                .thenReturn(null);

        PosOrderDto result =
                service.getOrder(5).orElseThrow();

        assertEquals("Customer #4",
                result.customerName());
    }

    private Order createOrder(int orderId) {
        Order order = mock(Order.class);

        when(order.getOrderId()).thenReturn(orderId);
        when(order.getUserId()).thenReturn(4);

        when(order.getShippingAmount())
                .thenReturn(BigDecimal.ZERO);

        return order;
    }
}
