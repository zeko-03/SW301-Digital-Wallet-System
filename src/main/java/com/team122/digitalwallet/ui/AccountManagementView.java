
package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.repository.UserRepository;
import com.team122.digitalwallet.service.AccountManagementService;
import com.team122.digitalwallet.service.AuthService;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AccountManagementView extends VBox {

    private final AuthService authService;
    private final AccountManagementService accountManagementService;
    private final UserRepository userRepository;

    public AccountManagementView(AuthService authService) {
        this.authService = authService;
        this.accountManagementService = new AccountManagementService();
        this.userRepository = new UserRepository();

        setSpacing(15);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("Account Management");
        Label statusLabel = new Label();
        Label messageLabel = new Label();

        Button suspendButton = new Button("Suspend Account");
        Button closeButton = new Button("Close Account");
        Button reactivateButton = new Button("Reactivate Account");
        Button refreshButton = new Button("Refresh Status");

        suspendButton.setOnAction(event ->
                updateAccountStatus(statusLabel, messageLabel, "suspend")
        );

        closeButton.setOnAction(event ->
                updateAccountStatus(statusLabel, messageLabel, "close")
        );

        reactivateButton.setOnAction(event ->
                updateAccountStatus(statusLabel, messageLabel, "reactivate")
        );

        refreshButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            loadAccountStatus(userId, statusLabel);
            messageLabel.setText("Account status refreshed.");
        });

        getChildren().addAll(
                title,
                statusLabel,
                suspendButton,
                closeButton,
                reactivateButton,
                refreshButton,
                messageLabel
        );

        Integer userId = authService.getCurrentUserId();

        if (userId != null) {
            loadAccountStatus(userId, statusLabel);
        } else {
            messageLabel.setText("Please log in first.");
        }
    }

    private void updateAccountStatus(
            Label statusLabel,
            Label messageLabel,
            String action) {

        Integer userId = authService.getCurrentUserId();

        if (userId == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        boolean updated;

        switch (action) {
            case "suspend":
                updated = accountManagementService.suspendAccount(userId);
                break;

            case "close":
                updated = accountManagementService.closeAccount(userId);
                break;

            case "reactivate":
                try {
                    User user = userRepository.findById(userId);

                    if (user == null
                            || !"APPROVED".equals(user.getVerificationStatus())) {
                        messageLabel.setText(
                                "Your identity verification must be approved before reactivation."
                        );
                        return;
                    }

                    updated = accountManagementService.reactivateAccount(userId);

                } catch (SQLException e) {
                    messageLabel.setText(
                            "Error checking verification status: " + e.getMessage()
                    );
                    return;
                }
                break;

            default:
                updated = false;
        }

        if (updated) {
            messageLabel.setText("Account status updated successfully.");
            loadAccountStatus(userId, statusLabel);

            if ("close".equals(action)) {
                authService.logout();
                messageLabel.setText(
                        "Account closed. Please log in again to continue."
                );
            }
        } else {
            messageLabel.setText("Could not update account status.");
        }
    }

    private void loadAccountStatus(int userId, Label statusLabel) {
        try {
            User user = userRepository.findById(userId);

            if (user != null) {
                statusLabel.setText(
                        "Account Status: " + user.getAccountStatus()
                );
            } else {
                statusLabel.setText("Account information not found.");
            }

        } catch (SQLException e) {
            statusLabel.setText(
                    "Error loading account status: " + e.getMessage()
            );
        }
    }
}
