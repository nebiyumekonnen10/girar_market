package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.util.List;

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
}