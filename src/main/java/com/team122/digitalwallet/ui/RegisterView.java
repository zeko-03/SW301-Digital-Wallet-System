
package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.repository.UserRepository;
import com.team122.digitalwallet.service.PasswordUtil;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class RegisterView extends VBox {

    private final UserRepository userRepository;

    public RegisterView() {
        userRepository = new UserRepository();

        setSpacing(12);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("Create Account");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        Button registerButton = new Button("Register");

        Label messageLabel = new Label();

        registerButton.setOnAction(event -> {
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (fullName.isBlank() || email.isBlank()
                    || phone.isBlank() || password.isBlank()
                    || confirmPassword.isBlank()) {
                messageLabel.setText("Please fill in all fields.");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                messageLabel.setText("Please enter a valid email address.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                messageLabel.setText("Passwords do not match.");
                return;
            }

            if (password.length() < 8) {
                messageLabel.setText("Password must be at least 8 characters.");
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhoneNumber(phone);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setAccountStatus("PENDING_VERIFICATION");
            user.setVerificationStatus("PENDING");

            try {
                int userId = userRepository.createUser(user);

                if (userId > 0) {
                    messageLabel.setText(
                            "Registration successful. Please complete identity verification."
                    );
                    fullNameField.clear();
                    emailField.clear();
                    phoneField.clear();
                    passwordField.clear();
                    confirmPasswordField.clear();
                } else {
                    messageLabel.setText(
                            "Registration failed. Email or phone number may already exist."
                    );
                }

            } catch (SQLException e) {
                messageLabel.setText(
                        "Registration failed: " + e.getMessage()
                );
            }
        });

        getChildren().addAll(
                title,
                fullNameField,
                emailField,
                phoneField,
                passwordField,
                confirmPasswordField,
                registerButton,
                messageLabel
        );
    }
}
