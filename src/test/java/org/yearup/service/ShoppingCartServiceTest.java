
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
        when(rows.findByUserIdAndProductIdAndVariantKey(4, 15, "")).thenReturn(row);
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

    @Test
    void removeExistingProduct()
    {
        CartItem row = existingItem();

        doAnswer(invocation ->
        {
            when(rows.findByUserId(4)).thenReturn(List.of());
            return null;
        }).when(rows).delete(row);

        ShoppingCart cart = service.removeProduct(4, 15);

        verify(rows).delete(row);
        assertTrue(cart.getItems().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(cart.getTotal()));
    }

    @Test
    void removingProductPreservesOtherItems()
    {
        CartItem firstRow = existingItem();

        Product secondProduct = new Product();
        secondProduct.setProductId(20);
        secondProduct.setPrice(new BigDecimal("4.99"));
        when(products.getById(20)).thenReturn(secondProduct);

        CartItem secondRow = new CartItem();
        secondRow.setUserId(4);
        secondRow.setProductId(20);
        secondRow.setQuantity(1);

        when(rows.findByUserId(4))
                .thenReturn(List.of(firstRow, secondRow));

        doAnswer(invocation ->
        {
            when(rows.findByUserId(4)).thenReturn(List.of(secondRow));
            return null;
        }).when(rows).delete(firstRow);

        ShoppingCart cart = service.removeProduct(4, 15);

        verify(rows).delete(firstRow);
        verify(rows, never()).delete(secondRow);
        verify(rows, never()).deleteByUserId(4);

        assertEquals(1, cart.getItems().size());
        assertEquals(1, cart.get(20).getQuantity());
        assertEquals(new BigDecimal("4.99"), cart.getTotal());
    }

    @Test
    void removingMissingProductKeepsCartUnchanged()
    {
        existingItem();

        ShoppingCart cart = service.removeProduct(4, 9999);

        verify(rows, never()).delete(any(CartItem.class));

        assertEquals(1, cart.getItems().size());
        assertEquals(2, cart.get(15).getQuantity());
        assertEquals(new BigDecimal("7.98"), cart.getTotal());
    }

    @Test
    void anotherUserCannotRemoveTheItem()
    {
        CartItem row = existingItem();

        ShoppingCart otherCart = service.removeProduct(7, 15);

        verify(rows).findByUserIdAndProductIdAndVariantKey(7, 15, "");
        verify(rows, never()).delete(any(CartItem.class));
        verify(rows, never()).deleteByUserId(anyInt());

        assertTrue(otherCart.getItems().isEmpty());
        assertEquals(2, row.getQuantity());

        ShoppingCart originalCart = service.getByUserId(4);

        assertEquals(2, originalCart.get(15).getQuantity());
        assertEquals(new BigDecimal("7.98"), originalCart.getTotal());
    }
}
