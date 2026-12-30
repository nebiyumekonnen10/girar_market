package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity(name = "OrderLineItem")
@Table(name = "order_line_items")
public class OrderLineItem
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_item_id", nullable = false)
    private int orderLineItemId;

    @Column(name = "order_id", nullable = false)
    private int orderId;

    @Column(name = "product_id", nullable = false)
    private int productId;

    @Column(name = "sales_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal salesPrice = BigDecimal.ZERO;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "discount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    protected OrderLineItem()
    {
    }

    public OrderLineItem(int orderId, Product product, int quantity)
    {
        this.orderId = orderId;
        productId = product.getProductId();
        salesPrice = product.getPrice();
        this.quantity = quantity;
    }

    public int getOrderLineItemId()
    {
        return orderLineItemId;
    }

    public int getOrderId()
    {
        return orderId;
    }

    public int getProductId()
    {
        return productId;
    }

    public BigDecimal getSalesPrice()
    {
        return salesPrice;
    }

    public int getQuantity()
    {
        return quantity;
    }

    public BigDecimal getDiscount()
    {
        return discount;
    }

    @Column(name = "customization", columnDefinition = "TEXT")
    private String customization;

    public OrderLineItem(int orderId, Product product,
                         int quantity, BigDecimal unitPrice,
                         String customization)
    {
        this(orderId, product, quantity);
        this.salesPrice = unitPrice;
        this.customization = customization;
    }

    public String getCustomization()
    {
        return customization;
    }
}
