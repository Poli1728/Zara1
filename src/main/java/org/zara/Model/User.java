package org.zara.Model;

public class User {
    private int id;
    private String username;
    private String fullName;
    private String email;
    private String role;

    public User(int id, String username, String fullName, String email) {
        this(id, username, fullName, email, "USER");
    }

    public User(int id, String username, String fullName, String email, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = (role == null || role.isBlank()) ? "USER" : role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }


    public String getRole() { return role; }
    public void setRole(String role) {
        this.role = (role == null || role.isBlank()) ? "USER" : role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}