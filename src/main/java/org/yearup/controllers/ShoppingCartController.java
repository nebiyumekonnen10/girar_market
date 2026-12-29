
package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    private int getUserId(Principal principal)
    {
        if (principal == null)
        {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        User user = userService.getByUserName(principal.getName());
        if (user == null)
        {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return user.getId();
    }

    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        return shoppingCartService.getByUserId(getUserId(principal));
    }

    @PostMapping("products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingCart addProduct(Principal principal, @PathVariable("productId") int productId)
    {
        ShoppingCart cart = shoppingCartService.addProduct(getUserId(principal), productId);
        if (cart == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return cart;
    }

    // Only quantity may be changed. The URL and login identify the cart row.
    public record QuantityRequest(Integer quantity) {}

    @PutMapping("products/{productId}")
    public ShoppingCart updateQuantity(Principal principal, @PathVariable("productId") int productId,
                                       @RequestBody QuantityRequest request)
    {
        int userId = getUserId(principal);
        if (request.quantity() == null || request.quantity() < 1)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        ShoppingCart cart = shoppingCartService.updateQuantity(userId, productId, request.quantity());
        if (cart == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return cart;
    }

    @DeleteMapping("products/{productId}")
    public ShoppingCart removeProduct(Principal principal, @PathVariable("productId") int productId)
    {
        return shoppingCartService.removeProduct(getUserId(principal), productId);
    }

    @DeleteMapping
    public ShoppingCart clearCart(Principal principal)
    {
        return shoppingCartService.clearCart(getUserId(principal));
    }
}
