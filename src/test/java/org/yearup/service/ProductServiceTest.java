package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductServiceTest
{
    @Test
    public void search_shouldReturn_allProductsWhenNoFiltersAreApplied()
    {
        // arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product bananas = new Product();
        bananas.setProductId(1);
        bananas.setName("Organic Bananas");
        bananas.setFeatured(true);

        Product spinach = new Product();
        spinach.setProductId(3);
        spinach.setName("Fresh Spinach");
        spinach.setFeatured(false);

        when(productRepository.findAll()).thenReturn(List.of(bananas, spinach));

        // act
        List<Product> actual = productService.search(null, null, null, null);

        // assert
        assertEquals(2, actual.size(),
                "Because searching without filters should return all products.");
    }

    @Test
    public void update_shouldSave_newStockQuantity()
    {
        // arrange
        ProductRepository productRepository = mock(ProductRepository.class);
        ProductService productService = new ProductService(productRepository);

        Product existingProduct = new Product();
        existingProduct.setProductId(1);
        existingProduct.setName("Organic Bananas");
        existingProduct.setStock(100);

        Product updatedProduct = new Product();
        updatedProduct.setName("Organic Bananas");
        updatedProduct.setStock(75);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        // act
        Product actual = productService.update(1, updatedProduct);

        // assert
        assertEquals(75, actual.getStock(),
                "Because updating a product should save the new stock quantity.");
    }
}