package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.ShoppingCartRepository;
import org.yearup.service.*;
import org.yearup.restaurant.model.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Principal;
import java.util.HexFormat;
import java.util.Comparator;

@RestController
@RequestMapping("/cart/restaurant")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class RestaurantCartController {

    private final ShoppingCartRepository rows;
    private final ShoppingCartService carts;
    private final ProductService products;
    private final UserService users;
    private final RestaurantController restaurant;

    private final PricingConfig pricing = PricingConfig.load();

    public RestaurantCartController(
            ShoppingCartRepository rows,
            ShoppingCartService carts,
            ProductService products,
            UserService users,
            RestaurantController restaurant) {

        this.rows = rows;
        this.carts = carts;
        this.products = products;
        this.users = users;
        this.restaurant = restaurant;
    }

    public record MealOrder(
            RestaurantController.MealRequest meal,
            Integer quantity) {
    }

    public record DrinkOrder(
            DrinkFlavor flavor,
            Size size,
            Integer quantity) {
    }

    public record SideOrder(
            SideType side,
            Integer quantity) {
    }

    public record QuantityRequest(Integer quantity) {
    }

    private int userId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        User user = users.getByUserName(principal.getName());

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED);
        }

        return user.getId();
    }

    private int quantity(Integer value) {

        if (value == null || value < 1 || value > 99) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be between 1 and 99.");
        }

        return value;
    }

    private Product findProduct(String code) {

        return products.search(null, null, null, null)
                .stream()
                .filter(Product::isRestaurant)
                .filter(product -> code.equals(product.getMenuCode()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant item is unavailable."));
    }

    private String variantKey(String description,
                              BigDecimal price) {

        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest((description + "|" + price.toPlainString())
                                    .getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private ShoppingCart add(
            int userId,
            String code,
            String description,
            BigDecimal price,
            int quantity) {

        Product product = findProduct(code);
        String variant = variantKey(description, price);

        CartItem row =
                rows.findByUserIdAndProductIdAndVariantKey(
                        userId, product.getProductId(), variant);

        if (row == null) {

            row = new CartItem();
            row.setUserId(userId);
            row.setProductId(product.getProductId());
            row.setVariantKey(variant);
            row.setCustomization(description);
            row.setCustomUnitPrice(price);
            row.setQuantity(quantity);

        } else {

            row.setQuantity(
                    quantity(row.getQuantity() + quantity));
        }

        rows.save(row);

        return carts.getByUserId(userId);
    }

    @PostMapping("/meals")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ShoppingCart addMeal(
            @RequestBody MealOrder request,
            Principal principal) {

        if (request == null || request.meal() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select a meal.");
        }

        var meal = request.meal();

        // Validate selections using the original pricing engine.
        restaurant.quote(meal);

        // Keep identical selections in the same order.
        var normalized = new RestaurantController.MealRequest(
                meal.type(),
                meal.size(),
                meal.preparation(),
                meal.ingredients().stream()
                        .sorted(Comparator.comparing(
                                item -> item.ingredient().name()))
                        .toList());

        var quote = restaurant.quote(normalized);

        return add(
                userId(principal),
                "PLATTER_" + meal.type().name(),
                quote.description(),
                quote.price(),
                quantity(request.quantity()));
    }

    @PostMapping("/drinks")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ShoppingCart addDrink(
            @RequestBody DrinkOrder request,
            Principal principal) {

        if (request == null || request.flavor() == null
                || request.size() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select a drink and size.");
        }

        Drink drink = new Drink(
                request.flavor(), request.size());

        return add(
                userId(principal),
                "DRINK_" + request.flavor().name(),
                drink.getDescription(),
                drink.calculatePrice(pricing),
                quantity(request.quantity()));
    }

    @PostMapping("/sides")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ShoppingCart addSide(
            @RequestBody SideOrder request,
            Principal principal) {

        if (request == null || request.side() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select a side.");
        }

        Side side = new Side(request.side());

        return add(
                userId(principal),
                "SIDE_" + request.side().name(),
                side.getDescription(),
                side.calculatePrice(pricing),
                quantity(request.quantity()));
    }

    private CartItem findCartItem(int userId, int cartItemId) {

        CartItem row = rows.findByUserIdAndCartItemId(
                userId, cartItemId);

        if (row == null || row.getVariantKey() == null
                || row.getVariantKey().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND);
        }

        Product product = products.getById(row.getProductId());

        if (product == null || !product.isRestaurant()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND);
        }

        return row;
    }

    @PutMapping("/{cartItemId}")
    @Transactional
    public ShoppingCart updateQuantity(
            @PathVariable int cartItemId,
            @RequestBody QuantityRequest request,
            Principal principal) {

        int userId = userId(principal);
        CartItem row = findCartItem(userId, cartItemId);

        row.setQuantity(quantity(
                request == null ? null : request.quantity()));

        rows.save(row);

        return carts.getByUserId(userId);
    }

    @DeleteMapping("/{cartItemId}")
    @Transactional
    public ShoppingCart removeItem(
            @PathVariable int cartItemId,
            Principal principal) {

        int userId = userId(principal);

        rows.delete(findCartItem(userId, cartItemId));

        return carts.getByUserId(userId);
    }
}