package org.zara.Model;

public class AuthService {

    private final UserDAO dao = new UserDAO();

    public boolean register(String username, String plainPassword, String fullname, String email) {
        User created = dao.register(username, plainPassword, fullname, email);
        return created != null;
    }

    public User login(String username, String plainPassword) {
        return dao.login(username, plainPassword);
    }
}