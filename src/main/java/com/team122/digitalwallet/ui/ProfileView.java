package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.service.AuthService;
import com.team122.digitalwallet.service.ProfileService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ProfileView extends VBox {

    private final AuthService authService;
    private final ProfileService profileService;

    public ProfileView(AuthService authService) {
        this.authService = authService;
        this.profileService = new ProfileService();

        setSpacing(12);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("My Profile");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");

        Label accountStatusLabel = new Label();
        Label verificationStatusLabel = new Label();
        Label messageLabel = new Label();

        Button updateButton = new Button("Update Profile");
        Button refreshButton = new Button("Refresh Profile");

        Label passwordTitle = new Label("Change Password");

        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current Password");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");

        Button changePasswordButton = new Button("Change Password");

        updateButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            boolean updated = profileService.updateProfile(
                    userId,
                    fullNameField.getText(),
                    emailField.getText(),
                    phoneField.getText()
            );

            messageLabel.setText(
                    updated ? "Profile updated successfully."
                            : "Could not update profile."
            );

            if (updated) {
                loadProfile(userId, fullNameField, emailField,
                        phoneField, accountStatusLabel,
                        verificationStatusLabel);
            }
        });

        refreshButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            loadProfile(userId, fullNameField, emailField,
                    phoneField, accountStatusLabel,
                    verificationStatusLabel);

            messageLabel.setText("Profile refreshed.");
        });

        changePasswordButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            String currentPassword = currentPasswordField.getText();
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (currentPassword.isBlank() || newPassword.isBlank()
                    || confirmPassword.isBlank()) {
                messageLabel.setText("Please complete all password fields.");
                return;
            }

            if (newPassword.length() < 8) {
                messageLabel.setText(
                        "New password must be at least 8 characters."
                );
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                messageLabel.setText("New passwords do not match.");
                return;
            }

            boolean changed = profileService.changePassword(
                    userId,
                    currentPassword,
                    newPassword
            );

            messageLabel.setText(
                    changed ? "Password changed successfully."
                            : "Could not change password. Check your current password."
            );

            if (changed) {
                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            }
        });

        getChildren().addAll(
                title,
                fullNameField,
                emailField,
                phoneField,
                accountStatusLabel,
                verificationStatusLabel,
                updateButton,
                refreshButton,
                passwordTitle,
                currentPasswordField,
                newPasswordField,
                confirmPasswordField,
                changePasswordButton,
                messageLabel
        );

        Integer userId = authService.getCurrentUserId();

        if (userId != null) {
            loadProfile(userId, fullNameField, emailField,
                    phoneField, accountStatusLabel,
                    verificationStatusLabel);
        } else {
            messageLabel.setText("Please log in to view your profile.");
        }
    }

    private void loadProfile(
            int userId,
            TextField fullNameField,
            TextField emailField,
            TextField phoneField,
            Label accountStatusLabel,
            Label verificationStatusLabel) {

        User user = profileService.getProfile(userId);

        if (user == null) {
            return;
        }

        fullNameField.setText(user.getFullName());
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhoneNumber());

        accountStatusLabel.setText(
                "Account Status: " + user.getAccountStatus()
        );

        verificationStatusLabel.setText(
                "Verification Status: " + user.getVerificationStatus()
        );
    }
}