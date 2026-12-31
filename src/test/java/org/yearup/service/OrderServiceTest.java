package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.*;
import org.yearup.repository.*;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({OrderService.class, ProfileService.class, ProductService.class})
class OrderServiceTest
{
    @Autowired private OrderService service;
    @Autowired private OrderRepository orders;
    @Autowired private OrderLineItemRepository lines;
    @Autowired private ShoppingCartRepository carts;
    @Autowired private ProfileRepository profiles;
    @Autowired private ProductRepository products;

    private void saveProfile(String address)
    {
        profiles.save(new Profile(4, "Test", "User", "", "test@example.com",
                address, "Seattle", "WA", "98101"));
    }

    private int saveProduct(String price)
    {
        Product product = new Product();
        product.setName("Sample");
        product.setPrice(new BigDecimal(price));
        return products.save(product).getProductId();
    }

    private void addItem(int userId, int productId, int quantity)
    {
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        carts.save(item);
    }

    @Test
    void pickupCheckoutSavesOneLinePerProduct()
    {
        saveProfile("100 Sample Street");
        int first = saveProduct("3.99");
        int second = saveProduct("4.99");
        addItem(4, first, 2);
        addItem(4, second, 1);

        Order order = service.checkout(4);

        assertTrue(order.getOrderId() > 0);
        assertEquals(4, order.getUserId());
        assertNotNull(order.getDate());
        assertEquals("", order.getAddress());
        assertEquals("", order.getCity());
        assertEquals("", order.getState());
        assertEquals("", order.getZip());
        assertEquals(0, order.getShippingAmount().signum());
        assertEquals(1, orders.count());
        List<OrderLineItem> saved = lines.findAll();
        assertEquals(2, saved.size());
        assertTrue(saved.stream().allMatch(line -> line.getOrderId() == order.getOrderId()));
        assertTrue(saved.stream().anyMatch(line -> line.getProductId() == first
                && line.getQuantity() == 2 && line.getSalesPrice().equals(new BigDecimal("3.99"))));
        assertTrue(saved.stream().anyMatch(line -> line.getProductId() == second
                && line.getQuantity() == 1 && line.getSalesPrice().equals(new BigDecimal("4.99"))));
        assertTrue(carts.findByUserId(4).isEmpty());
    }

    @Test
    void checkoutLeavesAnotherCustomersCartAlone()
    {
        saveProfile("100 Sample Street");
        int productId = saveProduct("3.99");
        addItem(4, productId, 1);
        addItem(7, productId, 3);

        service.checkout(4);

        assertEquals(3, carts.findByUserIdAndProductId(7, productId).getQuantity());
        assertEquals(1, lines.count());
    }

    @Test
    void emptyCartCannotCreateAnOrder()
    {
        saveProfile("100 Sample Street");
        assertThrows(OrderService.CheckoutException.class, () -> service.checkout(4));
        assertEquals(0, orders.count());
    }

    @Test
    void missingProfileLeavesTheCartIntact()
    {
        addItem(4, saveProduct("3.99"), 1);
        assertThrows(OrderService.CheckoutException.class, () -> service.checkout(4));
        assertEquals(1, carts.findByUserId(4).size());
        assertEquals(0, orders.count());
    }

    @Test
    void longProfileAddressDoesNotPreventPickup()
    {
        String address = "x".repeat(101);
        saveProfile(address);
        addItem(4, saveProduct("3.99"), 1);

        Order order = service.checkout(4);

        assertEquals("", order.getAddress());
        assertEquals(1, orders.count());
        assertEquals(1, lines.count());
        assertTrue(carts.findByUserId(4).isEmpty());
        assertEquals(address, profiles.findById(4).orElseThrow().getAddress());
    }

    @Test
    void pickupDoesNotRequireAnAddress()
    {
        saveProfile("");
        addItem(4, saveProduct("3.99"), 1);

        Order order = service.checkout(4);

        assertTrue(order.getOrderId() > 0);
        assertEquals("", order.getAddress());
        assertEquals("", order.getCity());
        assertEquals("", order.getState());
        assertEquals("", order.getZip());
        assertEquals(0, order.getShippingAmount().signum());
        assertEquals(1, orders.count());
        assertEquals(1, lines.count());
        assertTrue(carts.findByUserId(4).isEmpty());
    }


    // Let the service own the transaction so we can check the database after rollback.
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DirtiesContext
    void invalidSecondItemRollsBackTheOrderAndFirstLine()
    {
        saveProfile("100 Sample Street");
        addItem(4, saveProduct("3.99"), 2);
        addItem(4, saveProduct("4.99"), 0);

        assertThrows(OrderService.CheckoutException.class, () -> service.checkout(4));

        assertEquals(0, orders.count());
        assertEquals(0, lines.count());
        assertEquals(2, carts.findByUserId(4).size());
    }
}
