package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShoppingCartServiceTest
{
    private final ShoppingCartRepository rows = mock(ShoppingCartRepository.class);
    private final ProductService products = mock(ProductService.class);
    private final ShoppingCartService service = new ShoppingCartService(rows, products);

    private CartItem existingItem()
    {
        Product product = new Product();
        product.setProductId(15);
        product.setPrice(new BigDecimal("3.99"));
        when(products.getById(15)).thenReturn(product);

        CartItem row = new CartItem();
        row.setUserId(4);
        row.setProductId(15);
        row.setQuantity(2);
        when(rows.findByUserIdAndProductId(4, 15)).thenReturn(row);
        when(rows.findByUserId(4)).thenReturn(List.of(row));
        return row;
    }

    @Test
    void firstAddStartsAtOne()
    {
        when(products.getById(15)).thenReturn(new Product());
        service.addProduct(4, 15);
        verify(rows).save(argThat(row -> row.getUserId() == 4
                && row.getProductId() == 15 && row.getQuantity() == 1));
    }

    @Test
    void addingAgainIncreasesQuantityAndTotal()
    {
        CartItem row = existingItem();
        ShoppingCart cart = service.addProduct(4, 15);
        verify(rows).save(row);
        assertEquals(3, cart.get(15).getQuantity());
        assertEquals(new BigDecimal("11.97"), cart.getTotal());
    }

    @Test
    void updateReplacesQuantity()
    {
        CartItem row = existingItem();
        assertEquals(5, service.updateQuantity(4, 15, 5).get(15).getQuantity());
        verify(rows).save(row);
    }

    @Test
    void anotherUserCannotUpdateTheItem()
    {
        CartItem row = existingItem();
        assertNull(service.updateQuantity(7, 15, 5));
        assertEquals(2, row.getQuantity());
        verify(rows, never()).save(any(CartItem.class));
    }

    @Test
    void missingProductIsNotAdded()
    {
        assertNull(service.addProduct(4, 9999));
        verify(rows, never()).save(any(CartItem.class));
    }

    @Test
    void clearOnlyDeletesTheCurrentUsersItems()
    {
        assertTrue(service.clearCart(4).getItems().isEmpty());
        verify(rows).deleteByUserId(4);
        verify(rows, never()).deleteAll();
    }
}
