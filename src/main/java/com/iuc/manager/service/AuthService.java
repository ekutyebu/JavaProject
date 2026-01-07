package com.iuc.manager.service;

import com.iuc.manager.dao.UserDAO;
import com.iuc.manager.model.User;

import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO;
    private static User currentUser;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public boolean login(String username, String password) {
        if (userDAO.validatePassword(username, password)) {
            Optional<User> user = userDAO.findByUsername(username);
            if (user.isPresent()) {
                currentUser = user.get();
                return true;
            }
        }
        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }
}
