package com.team122.digitalwallet.ui;

import java.sql.SQLException;

import com.team122.digitalwallet.model.RefundRequest;
import com.team122.digitalwallet.service.RefundService;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class RefundView extends VBox {

    private final RefundService refundService;
    private final Integer userId;

    private final TableView<RefundRequest> requestsTable;
    private final Label messageLabel;

    private final TextField transactionIdField;
    private final TextArea reasonField;

    public RefundView() {
        this(new RefundService(), null);
    }

    public RefundView(RefundService refundService, Integer userId) {

        this.refundService = refundService;
        this.userId = userId;

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("My Refund Requests");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        messageLabel = new Label();

        transactionIdField = new TextField();
        transactionIdField.setPromptText("Original Transaction ID");
        transactionIdField.setMaxWidth(250);

        reasonField = new TextArea();
        reasonField.setPromptText("Enter the reason for requesting a refund...");
        reasonField.setPrefRowCount(3);

        Button submitButton = new Button("Submit Refund Request");
        submitButton.setOnAction(event -> submitRefund());

        requestsTable = new TableView<>();

        TableColumn<RefundRequest, Integer> idColumn =
                new TableColumn<>("Request ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("refundRequestId")
        );

        TableColumn<RefundRequest, Integer> transactionColumn =
                new TableColumn<>("Transaction ID");
        transactionColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionId")
        );

        TableColumn<RefundRequest, String> reasonColumn =
                new TableColumn<>("Reason");
        reasonColumn.setCellValueFactory(
                new PropertyValueFactory<>("reason")
        );

        TableColumn<RefundRequest, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        TableColumn<RefundRequest, String> dateColumn =
                new TableColumn<>("Created At");
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("createdAt")
        );

        TableColumn<RefundRequest, String> decisionColumn =
                new TableColumn<>("Decision Note");
        decisionColumn.setCellValueFactory(
                new PropertyValueFactory<>("decisionNote")
        );

        requestsTable.getColumns().add(idColumn);
        requestsTable.getColumns().add(transactionColumn);
        requestsTable.getColumns().add(reasonColumn);
        requestsTable.getColumns().add(statusColumn);
        requestsTable.getColumns().add(dateColumn);
        requestsTable.getColumns().add(decisionColumn);

        Button refreshButton = new Button("Refresh Requests");
        refreshButton.setOnAction(event -> refreshRequests());

        getChildren().add(title);
        getChildren().add(new Label("Submit a new refund request"));
        getChildren().add(new Label("Transaction ID:"));
        getChildren().add(transactionIdField);
        getChildren().add(new Label("Reason:"));
        getChildren().add(reasonField);
        getChildren().add(submitButton);
        getChildren().add(messageLabel);
        getChildren().add(requestsTable);
        getChildren().add(refreshButton);

        refreshRequests();
    }

    private void submitRefund() {

        if (userId == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "User Not Available",
                    "Please log in first."
            );
            return;
        }

        int transactionId;

        try {
            transactionId = Integer.parseInt(
                    transactionIdField.getText().trim()
            );
        } catch (NumberFormatException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Transaction ID",
                    "Please enter a valid transaction ID."
            );
            return;
        }

        String reason = reasonField.getText();

        if (reason == null || reason.trim().isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Reason",
                    "Please enter a reason for the refund."
            );
            return;
        }

        try {
            int requestId = refundService.submitRefundRequest(
                    userId,
                    transactionId,
                    reason
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Refund Request Submitted",
                    "Your refund request was submitted successfully.\n"
                    + "Request ID: " + requestId
            );

            transactionIdField.clear();
            reasonField.clear();
            refreshRequests();

        } catch (IllegalArgumentException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Refund Request Not Allowed",
                    e.getMessage()
            );

        } catch (SQLException e) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not submit the refund request: " + e.getMessage()
            );
        }
    }

    private void refreshRequests() {

        if (userId == null) {
            requestsTable.getItems().clear();
            messageLabel.setText(
                    "Please log in to view your refund requests."
            );
            return;
        }

        try {
            requestsTable.getItems().setAll(
                    refundService.getUserRequests(userId)
            );

            messageLabel.setText(
                    requestsTable.getItems().isEmpty()
                            ? "You have no refund requests."
                            : "Your refund requests are displayed below."
            );

        } catch (SQLException e) {

            messageLabel.setText(
                    "Could not load refund requests."
            );

            e.printStackTrace();
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}