package org.zara.Model;

import org.zara.Model.OrderItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDAO {

    public List<OrderItem> findAll() {
        List<OrderItem> list = new ArrayList<>();

        String sql = "SELECT id, name, size, color, image_url, unit_price, qty FROM order_items";

        Connection conn = Database.getConnection();
        try (
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(
                        new OrderItem(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getDouble("unit_price"),
                                rs.getString("size"),
                                rs.getString("color"),
                                rs.getString("image_url"),
                                rs.getInt("qty")
                        )
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public OrderItem insert(OrderItem item) {
        String sql = """
            INSERT INTO order_items (name, size, color, image_url, unit_price, qty)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getSize());
            ps.setString(3, item.getColor());
            ps.setString(4, item.getImageUrl());
            ps.setDouble(5, item.getUnitPrice());
            ps.setInt(6, item.getQty());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getInt(1));
                }
            }

            return item;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean update(OrderItem item) {
        if (item.getId() == 0) return false;

        String sql = """
            UPDATE order_items
               SET name = ?, size = ?, color = ?, image_url = ?, unit_price = ?, qty = ?
             WHERE id = ?
            """;
        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getSize());
            ps.setString(3, item.getColor());
            ps.setString(4, item.getImageUrl());
            ps.setDouble(5, item.getUnitPrice());
            ps.setInt(6, item.getQty());
            ps.setInt(7, item.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM order_items WHERE id = ?";

        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(OrderItem item) {
        return deleteById(item.getId());
    }
}