package com.iuc.manager.ui;

import com.iuc.manager.App;
import com.iuc.manager.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML
    private javafx.scene.control.TextField usernameField;

    @FXML
    private javafx.scene.control.PasswordField passwordField;

    @FXML
    private javafx.scene.control.Label errorLabel;

    private final com.iuc.manager.service.AuthService authService;

    public LoginController() {
        this.authService = new com.iuc.manager.service.AuthService();
    }

    @FXML
    public void initialize() {
        // Check DB Connection on Startup
        javafx.concurrent.Task<Void> dbCheckTask = new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws Exception {
                try (java.sql.Connection conn = com.iuc.manager.util.DatabaseUtil.getConnection()) {
                    if (conn == null || conn.isClosed()) {
                        throw new Exception("Connection closed");
                    }
                }
                return null;
            }
        };

        dbCheckTask.setOnFailed(e -> {
            errorLabel.setText("Warning: Cannot connect to Database. Please ensure MySQL is running.");
            dbCheckTask.getException().printStackTrace();
        });

        new Thread(dbCheckTask).start();
    }

    @FXML
    private javafx.scene.control.Button loginButton;

    @FXML
    private javafx.scene.control.ProgressIndicator loadingSpinner;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        // UI Feedback: Loading State
        setLoading(true);
        errorLabel.setText("");

        // Create Background Task to prevent UI Freeze
        javafx.concurrent.Task<Boolean> loginTask = new javafx.concurrent.Task<>() {
            @Override
            protected Boolean call() throws Exception {
                // Simulate network/db delay for better UX (optional, remove in prod if slow)
                Thread.sleep(800); 
                return authService.login(username, password);
            }
        };

        loginTask.setOnSucceeded(e -> {
            setLoading(false);
            if (loginTask.getValue()) {
                try {
                    App.setRoot("main_dashboard");
                } catch (IOException ex) {
                    errorLabel.setText("Error loading dashboard.");
                    ex.printStackTrace();
                }
            } else {
                errorLabel.setText("Invalid username or password.");
            }
        });

        loginTask.setOnFailed(e -> {
            setLoading(false);
            Throwable error = loginTask.getException();
            errorLabel.setText("Login failed: " + error.getMessage());
            error.printStackTrace();
        });

        new Thread(loginTask).start();
    }

    private void setLoading(boolean loading) {
        if (loadingSpinner != null) {
            loadingSpinner.setVisible(loading);
            loadingSpinner.setManaged(loading);
        }
        if (loginButton != null) {
            loginButton.setDisable(loading);
        }
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
    }
}
