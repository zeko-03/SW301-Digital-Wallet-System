package com.team122.digitalwallet.ui;

import java.sql.SQLException;
import java.util.Optional;

import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.service.BalanceLimitService;
import com.team122.digitalwallet.service.TransferService;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class TransferView extends VBox {

    private final int userId;
    private final TransferService transferService;
    private final BalanceLimitService balanceLimitService;

    private final TextField recipientField = new TextField();
    private final TextField amountField = new TextField();
    private final Label messageLabel = new Label();

    public TransferView(int userId, TransferService transferService, BalanceLimitService balanceLimitService) {
        this.userId = userId;
        this.transferService = transferService;
        this.balanceLimitService = balanceLimitService;

        setPadding(new Insets(20));
        setSpacing(10);
        setMaxWidth(420);

        Label title = new Label("Transfer Money");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        recipientField.setPromptText("Recipient email or phone number");
        amountField.setPromptText("Amount in EGP, e.g. 150.50");

        Button sendButton = new Button("Send");
        sendButton.setOnAction(event -> handleSend());

        messageLabel.setWrapText(true);

        getChildren().addAll(title,
                new Label("Recipient"), recipientField,
                new Label("Amount (EGP)"), amountField,
                sendButton, messageLabel);
    }

    private void handleSend() {
        String recipient = recipientField.getText();
        String amountText = amountField.getText();

        if (recipient.trim().isEmpty() || amountText.trim().isEmpty()) {
            showError("Please fill in both fields.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm transfer");
        confirm.setHeaderText(null);
        confirm.setContentText("Send " + amountText.trim() + " EGP to " + recipient.trim() + "?");
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }

        try {
            Transaction transfer = transferService.transfer(userId, recipient, amountText);

            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("Transfer completed. "
                    + balanceLimitService.formatMinorUnits(transfer.getAmountMinorUnits())
                    + " EGP sent. Reference: " + transfer.getReferenceNumber());
            recipientField.clear();
            amountField.clear();

        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("The transfer failed and no money was moved. (" + e.getMessage() + ")");
        }
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }
}
