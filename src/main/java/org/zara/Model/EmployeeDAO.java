package org.zara.Model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> findAll() {
        List<Employee> list = new ArrayList<>();

        String sql = "SELECT id, name, role, salary, photo_path FROM employees ORDER BY name";

        Connection conn = Database.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String role = rs.getString("role");
                double salary = rs.getDouble("salary");
                String photo = rs.getString("photo_path");

                list.add(new Employee(id, name, role, salary, photo));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Employee insert(Employee e) {
        String sql = "INSERT INTO employees (name, role, salary, photo_path) VALUES (?, ?, ?, ?)";

        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getRole());
            ps.setDouble(3, e.getSalary());
            ps.setString(4, e.getPhoto());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                System.err.println("[EmployeeDAO] Nessuna riga inserita.");
                return null;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    e.setId(id);
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }

        return e;
    }

    public boolean update(Employee e) {
        if (e.getId() == 0) {
            System.err.println("[EmployeeDAO] update: id mancante (0).");
            return false;
        }

        String sql = """
            UPDATE employees
               SET name = ?, role = ?, salary = ?, photo_path = ?
               WHERE id = ?
            """;

        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getRole());
            ps.setDouble(3, e.getSalary());
            ps.setString(4, e.getPhoto());
            ps.setInt(5,    e.getId());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";

        Connection conn = Database.getConnection();
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean delete(Employee e) {
        if (e.getId() == 0) {
            System.err.println("[EmployeeDAO] delete: id mancante (0).");
            return false;
        }
        return deleteById(e.getId());
    }
}