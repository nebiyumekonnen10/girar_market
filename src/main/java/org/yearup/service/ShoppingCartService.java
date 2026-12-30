
package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

@Service
public class ShoppingCartService
{
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();

        for (CartItem row : shoppingCartRepository.findByUserId(userId))
        {
            Product product = productService.getById(row.getProductId());
            if (product == null)
            {
                continue;
            }

            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());
            item.setCartItemId(row.getCartItemId());
            item.setCustomization(row.getCustomization());
            item.setCustomUnitPrice(row.getCustomUnitPrice());
            cart.add(item);
        }

        return cart;
    }

    @Transactional
    public ShoppingCart addProduct(int userId, int productId)
    {
        Product product = productService.getById(productId);
        if (product == null || product.isRestaurant())
        {
            return null;
        }

        Product selected = productService.getById(productId);
        if (selected != null && selected.isRestaurant())
        {
            return null;
        }

        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (row == null)
        {
            row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setQuantity(1);
        }
        else
        {
            row.setQuantity(row.getQuantity() + 1);
        }

        shoppingCartRepository.save(row);
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        Product selected = productService.getById(productId);
        if (selected != null && selected.isRestaurant())
        {
            return null;
        }

        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (row == null)
        {
            return null;
        }

        if (quantity < 1)
        {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        row.setQuantity(quantity);
        shoppingCartRepository.save(row);
        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart removeProduct(int userId, int productId)
    {
        Product selected = productService.getById(productId);
        if (selected != null && selected.isRestaurant())
        {
            return null;
        }

        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (row != null)
        {
            shoppingCartRepository.delete(row);
        }

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }
}
