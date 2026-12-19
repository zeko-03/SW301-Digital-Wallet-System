package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.Admin;
import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginView extends VBox {

    private final AuthService authService;

    public LoginView(AuthService authService) {
        this.authService = authService;

        setSpacing(15);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("Digital Wallet Login");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Password");
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        CheckBox showPassword = new CheckBox("Show password");

        showPassword.setOnAction(event -> {
            if (showPassword.isSelected()) {
                visiblePasswordField.setText(passwordField.getText());
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                visiblePasswordField.setVisible(true);
                visiblePasswordField.setManaged(true);
            } else {
                passwordField.setText(visiblePasswordField.getText());
                visiblePasswordField.setVisible(false);
                visiblePasswordField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
            }
        });

        Button loginButton = new Button("Login");
        Button adminLoginButton = new Button("Admin Login");

        Label messageLabel = new Label();

        loginButton.setOnAction(event -> {
            String email = emailField.getText().trim();
            String password = showPassword.isSelected()
                    ? visiblePasswordField.getText()
                    : passwordField.getText();

            if (email.isBlank() || password.isBlank()) {
                messageLabel.setText("Please enter your email and password.");
                return;
            }

            try {
                User user = authService.loginUser(email, password);

                if (user != null) {
                    messageLabel.setText("Login successful.");
                } else {
                    messageLabel.setText(
                            "Login failed. Check your details or account status."
                    );
                }
            } catch (Exception e) {
                messageLabel.setText("An error occurred during login.");
            }
        });

        adminLoginButton.setOnAction(event -> {
            String email = emailField.getText().trim();
            String password = showPassword.isSelected()
                    ? visiblePasswordField.getText()
                    : passwordField.getText();

            if (email.isBlank() || password.isBlank()) {
                messageLabel.setText("Please enter your email and password.");
                return;
            }

            try {
                Admin admin = authService.loginAdmin(email, password);

                if (admin != null) {
                    messageLabel.setText("Admin login successful.");
                } else {
                    messageLabel.setText("Admin login failed. Check your details.");
                }
            } catch (Exception e) {
                messageLabel.setText("An error occurred during login.");
            }
        });

        getChildren().addAll(
                title,
                emailField,
                passwordField,
                visiblePasswordField,
                showPassword,
                loginButton,
                adminLoginButton,
                messageLabel
        );
    }
}