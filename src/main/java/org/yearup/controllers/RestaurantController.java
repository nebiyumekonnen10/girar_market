
package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.restaurant.model.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/restaurant")
@CrossOrigin
public class RestaurantController {

    private final PricingConfig pricing = PricingConfig.load();

    public record IngredientSelection(
            Ingredient ingredient,
            boolean extra) {
    }

    public record MealRequest(
            PlatterType type,
            Size size,
            Preparation preparation,
            List<IngredientSelection> ingredients) {
    }

    public record PriceResponse(
            String description,
            BigDecimal price) {
    }

    // Return the original restaurant menu and prices.
    @GetMapping("/menu")
    public Map<String, Object> getMenu() {

        Map<String, Object> menu = new LinkedHashMap<>();

        menu.put("platterTypes",
                Arrays.stream(PlatterType.values())
                        .map(type -> Map.of(
                                "code", type.name(),
                                "name", type.getDisplayName()))
                        .toList());

        menu.put("sizes",
                Arrays.stream(Size.values())
                        .map(size -> Map.of(
                                "code", size.name(),
                                "name", size.getDisplayName(),
                                "basePrice", pricing.getBasePrice(size),
                                "meatPrice", pricing.getMeatPrice(size),
                                "extraMeatPrice", pricing.getExtraMeatPrice(size),
                                "premiumPrice", pricing.getPremiumPrice(size),
                                "extraPremiumPrice", pricing.getExtraPremiumPrice(size),
                                "drinkPrice", pricing.getDrinkPrice(size)))
                        .toList());

        menu.put("preparations",
                Arrays.stream(Preparation.values())
                        .map(preparation -> Map.of(
                                "code", preparation.name(),
                                "name", preparation.getDisplayName()))
                        .toList());

        menu.put("ingredients",
                Arrays.stream(Ingredient.values())
                        .map(ingredient -> Map.of(
                                "code", ingredient.name(),
                                "name", ingredient.getDisplayName(),
                                "category", ingredient.getCategory().name(),
                                "fastingFriendly", ingredient.isFastingFriendly(),
                                "extraAllowed",
                                ingredient.getCategory() != ToppingCategory.CONDIMENT
                                        && ingredient.getCategory() != ToppingCategory.INCLUDED_SIDE))
                        .toList());

        menu.put("signaturePlatters",
                Arrays.stream(SignatureRecipe.values())
                        .map(this::signatureDetails)
                        .toList());

        menu.put("drinks",
                Arrays.stream(DrinkFlavor.values())
                        .map(flavor -> Map.of(
                                "code", flavor.name(),
                                "name", flavor.getDisplayName()))
                        .toList());

        menu.put("sides",
                Arrays.stream(SideType.values())
                        .map(side -> Map.of(
                                "code", side.name(),
                                "name", side.getDisplayName(),
                                "price", pricing.getSidePrice(side)))
                        .toList());

        return menu;
    }

    private Map<String, Object> signatureDetails(SignatureRecipe recipe) {

        Platter platter = recipe.createPlatter();

        return Map.of(
                "code", recipe.name(),
                "name", recipe.getDisplayName(),
                "type", platter.getType().name(),
                "size", platter.getSize().name(),
                "preparation", platter.getPreparation().name(),
                "price", platter.calculatePrice(pricing),
                "description", platter.getDescription(),
                "ingredients", platter.getToppings().stream()
                        .map(topping -> new IngredientSelection(
                                topping.getIngredient(),
                                topping.isExtra()))
                        .toList());
    }

    // Calculate the price on the server.
    @PostMapping("/quote")
    public PriceResponse quote(@RequestBody MealRequest request) {

        if (request == null || request.ingredients() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Missing meal selections");
        }

        try {

            List<Topping> toppings = new ArrayList<>();

            for (IngredientSelection selection : request.ingredients()) {

                if (selection == null) {
                    throw new IllegalArgumentException("Invalid ingredient");
                }

                toppings.add(new Topping(
                        selection.ingredient(),
                        selection.extra()));
            }

            Platter platter = new Platter(
                    request.type(),
                    request.size(),
                    toppings,
                    request.preparation());

            return new PriceResponse(
                    platter.getDescription(),
                    platter.calculatePrice(pricing));

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage());
        }
    }
}
