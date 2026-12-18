package com.team122.digitalwallet.ui;

import java.sql.SQLException;

import com.team122.digitalwallet.model.RefundRequest;
import com.team122.digitalwallet.service.RefundService;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class RefundView extends VBox {

    private final RefundService refundService;
    private final Integer userId;

    private final TableView<RefundRequest> requestsTable;
    private final Label messageLabel;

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

        getChildren().addAll(
                title,
                messageLabel,
                requestsTable,
                refreshButton
        );

        refreshRequests();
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
}