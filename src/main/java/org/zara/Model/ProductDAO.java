package org.zara.Model;

import org.zara.SceneHandler;

import java.sql.*;
import java.util.*;

public class ProductDAO {

    public record Category(int id, String name) {}

    public record ProductSimple(
            int id, String name, String description,
            double price, int stock, String imageB64, String category
    ) {}


    public List<Category> findAllCategories() {
        Set<String> names = new LinkedHashSet<>();

        String sql = "SELECT category FROM products";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String cat = rs.getString("category");
                if (cat != null) {
                    cat = cat.trim();
                    if (!cat.isEmpty()) names.add(cat);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        List<Category> result = new ArrayList<>();
        for (String n : names) result.add(new Category(n.hashCode(), n));
        return result;
    }

    public int insertCategory(String name) {
        return name.hashCode();
    }


    public List<ProductSimple> findAllProductsSimple() {
        String sql = """
                SELECT id, name, description, price, image_b64, available, category
                FROM products
                ORDER BY id DESC
                """;

        List<ProductSimple> result = new ArrayList<>();

        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new ProductSimple(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("available"),
                        rs.getString("image_b64"),
                        rs.getString("category")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }

    public int insertProduct(String name, String description, double price,
                             String imageB64, int stock, String category) {

        String sql = """
            INSERT INTO products (name, description, price, image_b64, available, category)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setString(4, imageB64);
            ps.setInt(5, stock);
            ps.setString(6, category);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    SceneHandler.clearCache();
                    return keys.getInt(1);
                }
            }
            throw new RuntimeException("ID non generato");


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public void updateProduct(int id, String name, String description,
                              double price, String imageB64, int stock, String category) {

        String sql = """
            UPDATE products
            SET name = ?, description = ?, price = ?, image_b64 = ?, available = ?, category = ?
            WHERE id = ?
            """;

        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setString(4, imageB64);
            ps.setInt(5, stock);
            ps.setString(6, category);
            ps.setInt(7, id);

            ps.executeUpdate();
            SceneHandler.clearCache();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            SceneHandler.clearCache();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isAvailable(int productId, int qty) {
        String sql = "SELECT available FROM products WHERE id = ?";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                return rs.getInt("available") >= qty;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean decreaseStock(int productId, int qty) {
        String sql = """
        UPDATE products
        SET available = available - ?
        WHERE id = ? AND available >= ?
        """;

        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}