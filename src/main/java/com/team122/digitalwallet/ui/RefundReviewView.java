package com.team122.digitalwallet.ui;

import java.sql.SQLException;
import java.util.List;

import com.team122.digitalwallet.model.AuditLog;
import com.team122.digitalwallet.model.RefundRequest;
import com.team122.digitalwallet.service.RefundService;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class RefundReviewView extends VBox {

    private final RefundService refundService;
    private final Integer adminId;

    private final TableView<RefundRequest> requestsTable;
    private final TextArea decisionNote;

    public RefundReviewView() {
        this(new RefundService(), null);
    }

    public RefundReviewView(RefundService refundService, Integer adminId) {

        this.refundService = refundService;
        this.adminId = adminId;

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Refund Requests Review");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label description = new Label(
                "Select a pending request to review its details."
        );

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

        TableColumn<RefundRequest, Integer> userColumn =
                new TableColumn<>("User ID");
        userColumn.setCellValueFactory(
                new PropertyValueFactory<>("userId")
        );

        TableColumn<RefundRequest, String> reasonColumn =
                new TableColumn<>("Reason");
        reasonColumn.setCellValueFactory(
                new PropertyValueFactory<>("reason")
        );

        TableColumn<RefundRequest, String> dateColumn =
                new TableColumn<>("Created At");
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("createdAt")
        );

        TableColumn<RefundRequest, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        requestsTable.getColumns().add(idColumn);
        requestsTable.getColumns().add(transactionColumn);
        requestsTable.getColumns().add(userColumn);
        requestsTable.getColumns().add(reasonColumn);
        requestsTable.getColumns().add(dateColumn);
        requestsTable.getColumns().add(statusColumn);

        Label noteLabel = new Label(
                "Decision Note (required for rejection, optional for approval):"
        );

        decisionNote = new TextArea();
        decisionNote.setPromptText("Enter an optional approval note or a rejection reason...");
        decisionNote.setPrefRowCount(3);

        Button refreshButton = new Button("Refresh Requests");
        Button approveButton = new Button("Approve Selected Request");
        Button rejectButton = new Button("Reject Selected Request");
        Button auditButton = new Button("View Audit History");

        refreshButton.setOnAction(event -> refreshRequests());

        approveButton.setOnAction(event -> approveSelectedRequest());

        rejectButton.setOnAction(event -> rejectSelectedRequest());

        auditButton.setOnAction(event -> viewAuditHistory());

        VBox buttons = new VBox(10);

        buttons.getChildren().add(refreshButton);
        buttons.getChildren().add(approveButton);
        buttons.getChildren().add(rejectButton);
        buttons.getChildren().add(auditButton);

        getChildren().add(title);
        getChildren().add(description);
        getChildren().add(requestsTable);
        getChildren().add(noteLabel);
        getChildren().add(decisionNote);
        getChildren().add(buttons);

        refreshRequests();
    }

    private void refreshRequests() {

        try {
            requestsTable.getItems().setAll(
                    refundService.getAllRequests()
            );

        } catch (SQLException e) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not load refund requests: " + e.getMessage()
            );
        }
    }

    private void approveSelectedRequest() {

        RefundRequest selectedRequest =
                requestsTable.getSelectionModel().getSelectedItem();

        if (selectedRequest == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "No Request Selected",
                        "Please select a refund request first."
                );
                return;
        }

        if (adminId == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Admin Not Available",
                        "The current admin account has not been connected yet."
                );
                return;
        }

        try {
                boolean approved = refundService.approveRefundRequest(
                        selectedRequest.getRefundRequestId(),
                        adminId,
                        decisionNote.getText()
                );

                if (approved) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Refund Approved",
                        "The refund was completed successfully.\n"
                        + "The original transfer was reversed and the money "
                        + "was returned to the sender."
                );

                decisionNote.clear();
                refreshRequests();

                } else {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Refund Not Completed",
                        "The request could not be approved. "
                        + "It may no longer be pending, the original transfer "
                        + "may not be refundable, or the recipient may not "
                        + "have enough balance."
                );

                refreshRequests();
                }

        } catch (SQLException e) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "The refund could not be completed: " + e.getMessage()
                );
        }
    }

    private void rejectSelectedRequest() {

        RefundRequest selectedRequest =
                requestsTable.getSelectionModel().getSelectedItem();

        if (selectedRequest == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "No Request Selected",
                    "Please select a refund request first."
            );
            return;
        }

        if (adminId == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Admin Not Available",
                    "The current admin account has not been connected yet."
            );
            return;
        }

        String note = decisionNote.getText();

        if (note == null || note.trim().isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Decision Note",
                    "Please enter a reason for rejecting this request."
            );
            return;
        }

        try {
            boolean rejected = refundService.rejectRefundRequest(
                    selectedRequest.getRefundRequestId(),
                    adminId,
                    note
            );

            if (rejected) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Request Rejected",
                        "The refund request was rejected successfully."
                );

                decisionNote.clear();
                refreshRequests();

            } else {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Request Not Rejected",
                        "The request may have already been reviewed."
                );

                refreshRequests();
            }

        } catch (SQLException e) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not reject the request: " + e.getMessage()
            );
        }
    }

    private void viewAuditHistory() {

        RefundRequest selectedRequest =
                requestsTable.getSelectionModel().getSelectedItem();

        if (selectedRequest == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "No Request Selected",
                    "Please select a refund request first."
            );
            return;
        }

        try {
            List<AuditLog> logs = refundService.getAuditHistory(
                    selectedRequest.getRefundRequestId()
            );

            if (logs.isEmpty()) {
                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Audit History",
                        "No audit records found for this request."
                );
                return;
            }

            StringBuilder history = new StringBuilder();

            for (AuditLog log : logs) {

                history.append("Date: ")
                        .append(log.getCreatedAt())
                        .append("\n");

                history.append("Actor: ")
                        .append(log.getActorType())
                        .append("\n");

                history.append("Action: ")
                        .append(log.getAction())
                        .append("\n");

                history.append("Details: ")
                        .append(log.getDetails())
                        .append("\n");

                history.append("-------------------------\n");
            }

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Refund Audit History",
                    history.toString()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not load audit history: " + e.getMessage()
            );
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