package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class OrderService
{
    private final OrderRepository orders;
    private final OrderLineItemRepository lines;
    private final ShoppingCartRepository carts;
    private final ProfileService profiles;
    private final ProductService products;

    public OrderService(OrderRepository orders, OrderLineItemRepository lines,
                        ShoppingCartRepository carts, ProfileService profiles,
                        ProductService products)
    {
        this.orders = orders;
        this.lines = lines;
        this.carts = carts;
        this.profiles = profiles;
        this.products = products;
    }

    @Transactional
    public Order checkout(int userId)
    {
        // Lock the purchased rows so two checkouts cannot use the same cart.
        List<CartItem> items = carts.findByUserIdOrderByCartItemIdAsc(userId);
        if (items.isEmpty())
        {
            throw new CheckoutException("Your cart is empty.");
        }

        Profile profile = profiles.getByUserId(userId);
        if (profile == null)
        {
            throw new CheckoutException("Profile not found.");
        }
        Order order = orders.save(Order.forPickup(profile));
        for (CartItem item : items)
        {
            Product product = products.getById(item.getProductId());
            if (product == null || item.getQuantity() < 1)
            {
                throw new CheckoutException("Check the products and quantities in your cart.");
            }

            if (product.isRestaurant())
            {
                if (item.getCustomUnitPrice() == null
                        || item.getCustomUnitPrice().signum() < 0
                        || item.getCustomization() == null
                        || item.getCustomization().isBlank()
                        || item.getVariantKey() == null
                        || item.getVariantKey().isBlank())
                {
                    throw new CheckoutException(
                            "Invalid restaurant customization.");
                }

                lines.save(new OrderLineItem(
                        order.getOrderId(),
                        product,
                        item.getQuantity(),
                        item.getCustomUnitPrice(),
                        item.getCustomization()));
            }
            else
            {
                lines.save(new OrderLineItem(
                        order.getOrderId(),
                        product,
                        item.getQuantity()));
            }
        }

        // Only remove the rows included in this order.
        carts.deleteAll(items);
        return order;
    }

    public static class CheckoutException extends RuntimeException
    {
        public CheckoutException(String message)
        {
            super(message);
        }
    }
}
