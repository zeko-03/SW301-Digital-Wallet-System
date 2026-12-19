package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.IdentityVerification;
import com.team122.digitalwallet.service.AuthService;
import com.team122.digitalwallet.service.VerificationService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class VerificationView extends VBox {

    private final AuthService authService;
    private final VerificationService verificationService;

    public VerificationView(AuthService authService) {
        this.authService = authService;
        this.verificationService = new VerificationService();

        setSpacing(12);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("Identity Verification");

        ComboBox<String> documentTypeBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "National ID",
                        "Passport",
                        "Driving License"
                )
        );
        documentTypeBox.setPromptText("Select Document Type");

        TextField documentReferenceField = new TextField();
        documentReferenceField.setPromptText("Document Reference");

        Button submitButton = new Button("Submit Verification");

        Label messageLabel = new Label();

        ListView<String> verificationList = new ListView<>();
        verificationList.setPrefHeight(180);

        Button refreshButton = new Button("Refresh Status");

        submitButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            String documentType = documentTypeBox.getValue();
            String documentReference = documentReferenceField.getText().trim();

            if (documentType == null || documentReference.isBlank()) {
                messageLabel.setText("Please complete all fields.");
                return;
            }

            int result = verificationService.submitVerification(
                    userId,
                    documentType,
                    documentReference
            );

            if (result > 0) {
                messageLabel.setText("Verification submitted successfully.");
                documentTypeBox.setValue(null);
                documentReferenceField.clear();
                loadVerifications(userId, verificationList);
            } else {
                messageLabel.setText("Could not submit verification.");
            }
        });

        refreshButton.setOnAction(event -> {
            Integer userId = authService.getCurrentUserId();

            if (userId == null) {
                messageLabel.setText("Please log in first.");
                return;
            }

            loadVerifications(userId, verificationList);
        });

        getChildren().addAll(
                title,
                documentTypeBox,
                documentReferenceField,
                submitButton,
                messageLabel,
                refreshButton,
                verificationList
        );

        Integer userId = authService.getCurrentUserId();

        if (userId != null) {
            loadVerifications(userId, verificationList);
        }
    }

    private void loadVerifications(
            int userId,
            ListView<String> verificationList) {

        verificationList.getItems().clear();

        for (IdentityVerification verification :
                verificationService.getUserVerifications(userId)) {

            verificationList.getItems().add(
                    "Document: " + verification.getDocumentType()
                            + " | Status: " + verification.getStatus()
                            + " | Submitted: " + verification.getSubmittedAt()
            );
        }
    }
}