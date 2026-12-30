package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;
import org.yearup.restaurant.model.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestaurantOrderingTest {

    private final PricingConfig pricing = PricingConfig.load();

    @Test
    void signatureTibsUsesOriginalPosPrice() {
        assertEquals(new BigDecimal("25.00"),
                SignatureRecipe.SIGNATURE_TIBS
                        .createPlatter().calculatePrice(pricing));
    }

    @Test
    void signatureVegetarianUsesOriginalPosPrice() {
        assertEquals(new BigDecimal("19.00"),
                SignatureRecipe.SIGNATURE_VEGETARIAN
                        .createPlatter().calculatePrice(pricing));
    }

    @Test
    void signatureMeatComboUsesOriginalPosPrice() {
        assertEquals(new BigDecimal("31.00"),
                SignatureRecipe.SIGNATURE_MEAT_COMBO
                        .createPlatter().calculatePrice(pricing));
    }

    @Test
    void girarSpecialUsesOriginalPosPrice() {
        assertEquals(new BigDecimal("65.00"),
                SignatureRecipe.GIRAR_SPECIAL
                        .createPlatter().calculatePrice(pricing));
    }

    @Test
    void customTibsIncludesExtraMeatPrice() {
        Platter platter = new Platter(
                PlatterType.TIBS,
                Size.MEDIUM,
                List.of(
                        new Topping(Ingredient.BEEF_TIBS, true),
                        new Topping(Ingredient.GOMEN, false),
                        new Topping(Ingredient.INJERA, false)),
                Preparation.REGULAR);

        assertEquals(new BigDecimal("28.00"),
                platter.calculatePrice(pricing));
    }

    @Test
    void vegetarianPlatterRejectsMeat() {
        assertThrows(IllegalArgumentException.class, () ->
                new Platter(
                        PlatterType.VEGETARIAN,
                        Size.MEDIUM,
                        List.of(new Topping(Ingredient.BEEF_TIBS, false)),
                        Preparation.REGULAR));
    }

    @Test
    void largeDrinkUsesCorrectPrice() {
        Drink drink = new Drink(DrinkFlavor.COCA_COLA, Size.LARGE);

        assertEquals(new BigDecimal("5.00"),
                drink.calculatePrice(pricing));
    }

    @Test
    void sambusaUsesCorrectPrice() {
        Side side = new Side(SideType.SAMBUSA);

        assertEquals(new BigDecimal("4.00"),
                side.calculatePrice(pricing));
    }

    @Test
    void grocerySearchExcludesRestaurantProducts() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductService service = new ProductService(repository);

        Product grocery = new Product();
        grocery.setName("Berbere Spice");
        grocery.setPrice(new BigDecimal("8.99"));

        Product restaurant = new Product();
        restaurant.setName("Tibs");
        restaurant.setPrice(new BigDecimal("14.00"));
        restaurant.setProductType("RESTAURANT");
        restaurant.setMenuCode("PLATTER_TIBS");

        when(repository.findAll())
                .thenReturn(List.of(grocery, restaurant));

        assertEquals(List.of(grocery),
                service.search(null, null, null, null));
    }

    @Test
    void restaurantProductCanBeFoundByMenuCode() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductService service = new ProductService(repository);

        Product restaurant = new Product();
        restaurant.setProductType("RESTAURANT");
        restaurant.setMenuCode("PLATTER_TIBS");

        when(repository.findByMenuCode("PLATTER_TIBS"))
                .thenReturn(Optional.of(restaurant));

        assertSame(restaurant,
                service.getRestaurantProduct("PLATTER_TIBS"));
    }
}