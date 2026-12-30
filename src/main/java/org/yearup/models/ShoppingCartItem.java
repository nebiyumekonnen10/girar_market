package org.yearup.models;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ShoppingCartItem
{
    private Product product = null;
    private int quantity = 1;
    private BigDecimal discountPercent = BigDecimal.ZERO;

    public Product getProduct()
    {
        return product;
    }

    public void setProduct(Product product)
    {
        this.product = product;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public void setQuantity(int quantity)
    {
        this.quantity = quantity;
    }

    public BigDecimal getDiscountPercent()
    {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent)
    {
        this.discountPercent = discountPercent;
    }

    @JsonIgnore
    public int getProductId()
    {
        return this.product.getProductId();
    }

    public BigDecimal getLineTotal()
    {
        BigDecimal basePrice = getUnitPrice();
        BigDecimal subTotal = basePrice.multiply(BigDecimal.valueOf(this.quantity));
        BigDecimal discountAmount = subTotal.multiply(discountPercent);

        return subTotal.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private int cartItemId;
    private String customization;
    private BigDecimal customUnitPrice;

    public int getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId) {
        this.cartItemId = cartItemId;
    }

    public String getCustomization() {
        return customization;
    }

    public void setCustomization(String customization) {
        this.customization = customization;
    }

    public void setCustomUnitPrice(BigDecimal customUnitPrice) {
        this.customUnitPrice = customUnitPrice;
    }

    public BigDecimal getUnitPrice() {
        return customUnitPrice != null
                ? customUnitPrice
                : product.getPrice();
    }

    @JsonIgnore
    public int getCartKey() {
        return product.isRestaurant()
                ? -cartItemId
                : product.getProductId();
    }
}
