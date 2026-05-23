package com.wordrush.controller;

import com.wordrush.model.Player;
import com.wordrush.util.PlayerDAO;
import com.wordrush.util.SceneManager;
import com.wordrush.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         messageLabel;
    @FXML private Button        loginButton;
    @FXML private Button        registerButton;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please fill in both fields.", "error");
            return;
        }

        try {
            Player player = PlayerDAO.login(username, password);
            if (player != null) {
                SessionManager.setCurrentPlayer(player);
                SceneManager.switchTo(SceneManager.LOBBY_SCREEN);
            } else {
                showMessage("Invalid username or password.", "error");
            }
        } catch (SQLException e) {
            showMessage("Database error: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please fill in both fields.", "error");
            return;
        }
        if (username.length() < 3) {
            showMessage("Username must be at least 3 characters.", "error");
            return;
        }
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters.", "error");
            return;
        }

        try {
            Player player = PlayerDAO.register(username, password);
            if (player != null) {
                SessionManager.setCurrentPlayer(player);
                SceneManager.switchTo(SceneManager.LOBBY_SCREEN);
            } else {
                showMessage("Username already taken. Try another.", "error");
            }
        } catch (SQLException e) {
            showMessage("Database error: " + e.getMessage(), "error");
            e.printStackTrace();
        }
    }

    private void showMessage(String msg, String type) {
        messageLabel.setText(msg);
        messageLabel.getStyleClass().removeAll("success", "error");
        messageLabel.getStyleClass().add(type);
    }
}
