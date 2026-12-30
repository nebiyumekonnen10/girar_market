package org.yearup.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity(name = "CustomerOrder")
@Table(name = "orders")
public class Order
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id", nullable = false)
    private int orderId;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @Column(name = "address", nullable = false, length = 100)
    private String address;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "state", nullable = false, length = 50)
    private String state;

    @Column(name = "zip", nullable = false, length = 20)
    private String zip;

    @Column(name = "shipping_amount", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal shippingAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.NEW;

    @Column(name = "status_updated_at", nullable = false)
    private LocalDateTime statusUpdatedAt;

    @Column(name = "status_updated_by")
    private Integer statusUpdatedBy;

    protected Order()
    {
    }

    public Order(Profile profile)
    {
        userId = profile.getUserId();
        date = currentTimestamp();
        address = profile.getAddress();
        city = profile.getCity();
        state = profile.getState();
        zip = profile.getZip();

        status = OrderStatus.NEW;
        statusUpdatedAt = date;
        statusUpdatedBy = null;
    }

    // Pickup orders do not need a customer delivery address.
    public static Order forPickup(Profile profile)
    {
        Order order = new Order(profile);
        order.address = "";
        order.city = "";
        order.state = "";
        order.zip = "";
        return order;
    }

    @PrePersist
    private void initializeStatus()
    {
        if (status == null) {
            status = OrderStatus.NEW;
        }

        if (statusUpdatedAt == null) {
            statusUpdatedAt = currentTimestamp();
        }
    }

    public int getOrderId()
    {
        return orderId;
    }

    public int getUserId()
    {
        return userId;
    }

    public LocalDateTime getDate()
    {
        return date;
    }

    public String getAddress()
    {
        return address;
    }

    public String getCity()
    {
        return city;
    }

    public String getState()
    {
        return state;
    }

    public String getZip()
    {
        return zip;
    }

    public BigDecimal getShippingAmount()
    {
        return shippingAmount;
    }

    public OrderStatus getStatus()
    {
        return status;
    }

    public LocalDateTime getStatusUpdatedAt()
    {
        return statusUpdatedAt;
    }

    public Integer getStatusUpdatedBy()
    {
        return statusUpdatedBy;
    }

    public void updateStatus(OrderStatus next, int employeeId)
    {
        if (employeeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid employee ID.");
        }

        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + status + " to " + next);
        }

        status = next;
        statusUpdatedAt = currentTimestamp();
        statusUpdatedBy = employeeId;
    }

    // Match the second-level precision of MySQL DATETIME.
    private static LocalDateTime currentTimestamp() {
        return LocalDateTime.now()
                .truncatedTo(ChronoUnit.SECONDS);
    }
}
