package org.zara.Model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.zara.Model.*;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OrderService {

    private static final OrderService INSTANCE = new OrderService();
    public static OrderService getInstance() { return INSTANCE; }

    private final ObservableList<Order> orders = FXCollections.observableArrayList();

    private OrderService() {}

    public ObservableList<Order> list() {
        return orders;
    }

    public Order checkoutFromCart(List<CartItem> cartItems, String fullName, String address,
                                  double shipping, double discount) {
        List<OrderItem> items = new ArrayList<>();
        double subtotal = 0.0;
        for (CartItem c : cartItems) {
            OrderItem oi = new OrderItem(
                    c.getItemId(),
                    c.getName(),
                    c.getUnitPrice(),
                    c.getSize(),
                    c.getColor(),
                    c.getImageUrl(),
                    c.getQty()
            );
            items.add(oi);
            subtotal += oi.getLineTotal();
        }
        double total = subtotal + shipping - discount;
        int id = Integer.parseInt(nextOrderId());

        Order o = new Order(id, Instant.now(), OrderStatus.PAID, items,
                subtotal, shipping, discount, total, fullName, address);
        orders.add(0, o);
        return o;
    }

    public String nextOrderId() {
        var now = ZonedDateTime.now();
        return String.format("ORD-%04d%02d%02d-%02d%02d%02d-%03d",
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond(), now.getNano()/1_000_000);
    }
}