package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.IdentityVerification;
import com.team122.digitalwallet.service.VerificationService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class IdentityReviewView extends VBox {

    private final int adminId;
    private final VerificationService verificationService;
    private final TableView<IdentityVerification> table;

    private final Label messageLabel = new Label();

    public IdentityReviewView(int adminId) {
        this.adminId = adminId;
        this.verificationService = new VerificationService();
        this.table = new TableView<>();

        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("Identity Verification Review");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label description = new Label(
                "Review pending identity verification requests."
        );

        TableColumn<IdentityVerification, Integer> idColumn =
                new TableColumn<>("Verification ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("verificationId")
        );

        TableColumn<IdentityVerification, Integer> userColumn =
                new TableColumn<>("User ID");
        userColumn.setCellValueFactory(
                new PropertyValueFactory<>("userId")
        );

        TableColumn<IdentityVerification, String> typeColumn =
                new TableColumn<>("Document Type");
        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("documentType")
        );

        TableColumn<IdentityVerification, String> referenceColumn =
                new TableColumn<>("Document Reference");
        referenceColumn.setCellValueFactory(
                new PropertyValueFactory<>("documentReference")
        );

        TableColumn<IdentityVerification, String> dateColumn =
                new TableColumn<>("Submitted At");
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("submittedAt")
        );

        table.getColumns().add(idColumn);
        table.getColumns().add(userColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(referenceColumn);
        table.getColumns().add(dateColumn);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(
                new Label("No pending identity verification requests.")
        );

        Button refreshButton = new Button("Refresh");
        Button approveButton = new Button("Approve Selected");
        Button rejectButton = new Button("Reject Selected");

        refreshButton.setOnAction(event -> refresh());
        approveButton.setOnAction(event -> approveSelected());
        rejectButton.setOnAction(event -> rejectSelected());

        HBox buttons = new HBox(
                10, refreshButton, approveButton, rejectButton
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                title,
                description,
                table,
                buttons,
                messageLabel
        );

        refresh();
    }

    private void refresh() {
        table.setItems(
                FXCollections.observableArrayList(
                        verificationService.getPendingVerifications()
                )
        );

        messageLabel.setText(
                "Pending requests: " + table.getItems().size()
        );
    }

    private void approveSelected() {
        IdentityVerification selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            messageLabel.setText("Please select a request first.");
            return;
        }

        boolean approved = verificationService.approveVerification(
                selected.getVerificationId(), adminId
        );

        if (approved) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Verification approved successfully. The user's wallet has been created."
            ).showAndWait();

            refresh();
        } else {
            messageLabel.setText(
                    "Could not approve this request. Please check the application output."
            );
        }
    }

    private void rejectSelected() {
        IdentityVerification selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            messageLabel.setText("Please select a request first.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Verification");
        dialog.setHeaderText("Reject Identity Verification");
        dialog.setContentText("Enter rejection reason:");

        String reason = dialog.showAndWait().orElse("");

        if (reason.isBlank()) {
            messageLabel.setText("A rejection reason is required.");
            return;
        }

        boolean rejected = verificationService.rejectVerification(
                selected.getVerificationId(), adminId, reason
        );

        if (rejected) {
            messageLabel.setText("Verification rejected successfully.");
            refresh();
        } else {
            messageLabel.setText("Could not reject this request.");
        }
    }
}
