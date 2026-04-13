package com.library.frontend;

import com.library.backend.DatabaseFake;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    protected void handleLogin(ActionEvent event) {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter username and password!");
            return;
        }

        DatabaseFake.User user = DatabaseFake.authenticate(username, password);

        if (user == null) {
            lblError.setText("Invalid credentials!");
        } else {
            lblError.setText("");
            System.out.println("Login successful as: " + user.role);
            try {
                if (DatabaseFake.ADMIN_ROLE.equals(user.role)) {
                    App.setRoot("admin", "Admin Dashboard - Library Management");
                } else {
                    App.setRoot("user", "User Dashboard - Library Management");
                }
            } catch (IOException e) {
                e.printStackTrace();
                lblError.setText("Failed to load dashboard.");
            }
        }
    }
}
