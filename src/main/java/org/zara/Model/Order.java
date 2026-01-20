package org.zara.Model;

import java.time.Instant;
import java.util.List;

public class Order {

    private int id;
    private int userId;
    private final Instant createdAt;
    private OrderStatus status;
    private final List<OrderItem> items;
    private final double subtotal;
    private final double shipping;
    private final double discount;
    private final double total;
    private final String fullName;
    private final String address;

    public Order(int id, int userId, Instant createdAt, OrderStatus status, List<OrderItem> items,
                 double subtotal, double shipping, double discount, double total,
                 String fullName, String address) {
        this.id = id;
        this.userId = userId;
        this.createdAt = createdAt;
        this.status = status;
        this.items = items;
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.discount = discount;
        this.total = total;
        this.fullName = fullName;
        this.address = address;
    }

    public Order(int userId, Instant createdAt, OrderStatus status, List<OrderItem> items,
                 double subtotal, double shipping, double discount, double total,
                 String fullName, String address) {
        this(0, userId, createdAt, status, items, subtotal, shipping, discount, total, fullName, address);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Instant getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public List<OrderItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getShipping() { return shipping; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
    public String getFullName() { return fullName; }
    public String getAddress() { return address; }
}