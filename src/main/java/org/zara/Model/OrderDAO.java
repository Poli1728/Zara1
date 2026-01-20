package org.zara.Model;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public Order insert(Order order) {
        String sqlOrder = """
            INSERT INTO orders (user_id, created_at, status, subtotal, shipping, discount, total, full_name, address)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String sqlItem = """
            INSERT INTO order_items (order_id, name, size, color, image_url, unit_price, qty)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        Connection conn = Database.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, order.getUserId());
                psOrder.setString(2, order.getCreatedAt().toString());
                psOrder.setString(3, order.getStatus().name());
                psOrder.setDouble(4, order.getSubtotal());
                psOrder.setDouble(5, order.getShipping());
                psOrder.setDouble(6, order.getDiscount());
                psOrder.setDouble(7, order.getTotal());
                psOrder.setString(8, order.getFullName());
                psOrder.setString(9, order.getAddress());
                psOrder.executeUpdate();

                try (ResultSet keys = psOrder.getGeneratedKeys()) {
                    if (keys.next()) {
                        order.setId(keys.getInt(1));
                    } else {
                        throw new SQLException();
                    }
                }
            }

            if (order.getItems() != null && !order.getItems().isEmpty()) {
                try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                    for (OrderItem item : order.getItems()) {
                        psItem.setInt(1, order.getId());
                        psItem.setString(2, item.getName());
                        psItem.setString(3, item.getSize());
                        psItem.setString(4, item.getColor());
                        psItem.setString(5, item.getImageUrl());
                        psItem.setDouble(6, item.getUnitPrice());
                        psItem.setInt(7, item.getQty());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return order;

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
            return null;
        }
    }

    public List<Order> findAll() {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        Connection conn = Database.getConnection();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(mapOrderWithItems(rs, conn));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public List<Order> findAllByUser(int userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        Connection conn = Database.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrderWithItems(rs, conn));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public Order findById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        Connection conn = Database.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrderWithItems(rs, conn);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateStatus(int orderId, OrderStatus newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        Connection conn = Database.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean updateStatus(Order order, OrderStatus newStatus) {
        boolean ok = updateStatus(order.getId(), newStatus);
        if (ok) order.setStatus(newStatus);
        return ok;
    }

    public boolean deleteById(int id) {
        String sqlItems = "DELETE FROM order_items WHERE order_id = ?";
        String sqlOrder = "DELETE FROM orders WHERE id = ?";
        Connection conn = Database.getConnection();

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psItems = conn.prepareStatement(sqlItems);
                 PreparedStatement psOrder = conn.prepareStatement(sqlOrder)) {

                psItems.setInt(1, id);
                psItems.executeUpdate();

                psOrder.setInt(1, id);
                int affected = psOrder.executeUpdate();

                conn.commit();
                conn.setAutoCommit(true);
                return affected > 0;
            }

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
            return false;
        }
    }

    public boolean delete(Order order) {
        return deleteById(order.getId());
    }

    public boolean deleteAllByUser(int userId) {
        String sqlItems = """
            DELETE FROM order_items
            WHERE order_id IN (SELECT id FROM orders WHERE user_id = ?)
            """;
        String sqlOrders = "DELETE FROM orders WHERE user_id = ?";
        Connection conn = Database.getConnection();

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement psItems = conn.prepareStatement(sqlItems);
                 PreparedStatement psOrders = conn.prepareStatement(sqlOrders)) {

                psItems.setInt(1, userId);
                psItems.executeUpdate();

                psOrders.setInt(1, userId);
                psOrders.executeUpdate();

                conn.commit();
                conn.setAutoCommit(true);
                return true;
            }

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
            return false;
        }
    }

    private Order mapOrderWithItems(ResultSet rs, Connection conn) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        Instant createdAt = Instant.parse(rs.getString("created_at"));
        OrderStatus status = OrderStatus.valueOf(rs.getString("status"));
        double subtotal = rs.getDouble("subtotal");
        double shipping = rs.getDouble("shipping");
        double discount = rs.getDouble("discount");
        double total = rs.getDouble("total");
        String fullName = rs.getString("full_name");
        String address = rs.getString("address");
        List<OrderItem> items = loadItemsForOrder(id, conn);

        return new Order(id, userId, createdAt, status, items,
                subtotal, shipping, discount, total, fullName, address);
    }

    private List<OrderItem> loadItemsForOrder(int orderId, Connection conn) throws SQLException {
        String sql = "SELECT id, name, size, color, image_url, unit_price, qty FROM order_items WHERE order_id = ?";
        List<OrderItem> items = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("unit_price"),
                            rs.getString("size"),
                            rs.getString("color"),
                            rs.getString("image_url"),
                            rs.getInt("qty")
                    ));
                }
            }
        }

        return items;
    }
}
