package org.zara.Model;

import java.sql.*;

public class UserDAO {


    public boolean existsUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore existsUsername", e);
        }
    }


    public User register(String username, String plainPassword, String fullName, String email) {
        if (existsUsername(username)) return null;

        System.out.println("Username check: non esistente");
        System.out.println("Utente registrato");

        String hash = PasswordUtil.hash(plainPassword);

        String sql = "INSERT INTO users (username, password_hash, full_name, email, role) VALUES (?, ?, ?, ?, 'USER')";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new User(id, username, fullName, email, "USER");
                }
            }
            throw new RuntimeException("Nessun id generato in register()");
        } catch (SQLException e) {
            throw new RuntimeException("Errore register", e);
        }
    }


    public User login(String username, String plainPassword) {
        String sql = "SELECT id, username, password_hash, full_name, email, role FROM users WHERE username = ? LIMIT 1";
        Connection c = Database.getConnection();
        try (
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                int id = rs.getInt("id");
                String u = rs.getString("username");
                String hash = rs.getString("password_hash");
                String fullName = rs.getString("full_name");
                String email = rs.getString("email");
                String role = rs.getString("role");

                System.out.println("Utente trovato");
                System.out.println(hash);


                if (!PasswordUtil.verify(plainPassword, hash)) return null;

                System.out.println("password corretta");

                return new User(id, u, fullName, email, role);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Errore login", e);
        }
    }
}