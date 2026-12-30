package org.yearup.models;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "shopping_cart")
public class CartItem
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_item_id")
    private int cartItemId;

    @Column(name = "user_id")
    private int userId;

    @Column(name = "product_id")
    private int productId;

    @Column(name = "quantity")
    private int quantity = 1;

    public int getCartItemId()
    {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId)
    {
        this.cartItemId = cartItemId;
    }

    public int getUserId()
    {
        return userId;
    }

    public void setUserId(int userId)
    {
        this.userId = userId;
    }

    public int getProductId()
    {
        return productId;
    }

    public void setProductId(int productId)
    {
        this.productId = productId;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public void setQuantity(int quantity)
    {
        this.quantity = quantity;
    }

    @org.hibernate.annotations.ColumnDefault("''")
    @Column(name = "variant_key", nullable = false, length = 64)
    private String variantKey = "";

    @Column(name = "customization", columnDefinition = "TEXT")
    private String customization;

    @Column(name = "custom_unit_price", precision = 10, scale = 2)
    private BigDecimal customUnitPrice;

    public String getVariantKey() {
        return variantKey;
    }

    public void setVariantKey(String variantKey) {
        this.variantKey = variantKey;
    }

    public String getCustomization() {
        return customization;
    }

    public void setCustomization(String customization) {
        this.customization = customization;
    }

    public BigDecimal getCustomUnitPrice() {
        return customUnitPrice;
    }

    public void setCustomUnitPrice(BigDecimal customUnitPrice) {
        this.customUnitPrice = customUnitPrice;
    }
}
