package com.team122.digitalwallet.ui;

import java.sql.SQLException;

import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.service.BalanceLimitService;
import com.team122.digitalwallet.service.TransactionService;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class SuspiciousTransactionsView extends VBox {

    private static final int RECENT_COUNT = 50;

    private final int adminId;
    private final TransactionService transactionService;
    private final BalanceLimitService balanceLimitService;

    private final TableView<Transaction> flaggedTable = new TableView<>();
    private final TableView<Transaction> recentTable = new TableView<>();
    private final TextField reasonField = new TextField();
    private final Label messageLabel = new Label();

    public SuspiciousTransactionsView(int adminId, TransactionService transactionService,
                                      BalanceLimitService balanceLimitService) {
        this.adminId = adminId;
        this.transactionService = transactionService;
        this.balanceLimitService = balanceLimitService;

        setPadding(new Insets(20));
        setSpacing(10);

        Label title = new Label("Suspicious Transactions");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        buildTable(flaggedTable, true);
        flaggedTable.setPrefHeight(200);
        flaggedTable.setPlaceholder(new Label("No flagged transactions."));

        Button unflagButton = new Button("Clear flag of selected");
        unflagButton.setOnAction(event -> handleUnflag());

        buildTable(recentTable, false);
        recentTable.setPrefHeight(200);
        recentTable.setPlaceholder(new Label("No transactions yet."));

        reasonField.setPromptText("Reason for flagging");
        Button flagButton = new Button("Flag selected");
        flagButton.setOnAction(event -> handleFlag());

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refresh());

        messageLabel.setWrapText(true);

        getChildren().addAll(title, refreshButton,
                new Label("Flagged transactions"), flaggedTable, unflagButton,
                new Label("Recent transactions (all users)"), recentTable,
                new HBox(8, reasonField, flagButton),
                messageLabel);

        refresh();
    }

    private void buildTable(TableView<Transaction> table, boolean showFlagDetails) {
        TableColumn<Transaction, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getTransactionId())));

        TableColumn<Transaction, String> referenceColumn = new TableColumn<>("Reference");
        referenceColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReferenceNumber()));

        TableColumn<Transaction, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));

        TableColumn<Transaction, String> amountColumn = new TableColumn<>("Amount (EGP)");
        amountColumn.setCellValueFactory(data -> new SimpleStringProperty(
                balanceLimitService.formatMinorUnits(data.getValue().getAmountMinorUnits())));

        TableColumn<Transaction, String> dateColumn = new TableColumn<>("Date (UTC)");
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCreatedAt()));

        table.getColumns().add(idColumn);
        table.getColumns().add(referenceColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(dateColumn);

        if (showFlagDetails) {
            TableColumn<Transaction, String> reasonColumn = new TableColumn<>("Reason");
            reasonColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFlagReason()));

            TableColumn<Transaction, String> flaggedByColumn = new TableColumn<>("Flagged by");
            flaggedByColumn.setCellValueFactory(data -> new SimpleStringProperty(
                    data.getValue().getFlaggedByAdminId() == null
                            ? "System" : "Admin " + data.getValue().getFlaggedByAdminId()));

            table.getColumns().add(reasonColumn);
            table.getColumns().add(flaggedByColumn);
        }
    }

    public void refresh() {
        try {
            flaggedTable.getItems().setAll(transactionService.getSuspiciousTransactions());
            recentTable.getItems().setAll(transactionService.getRecentTransactions(RECENT_COUNT));
        } catch (SQLException e) {
            showError("Could not load transactions: " + e.getMessage());
        }
    }

    private void handleFlag() {
        Transaction selected = recentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a transaction to flag.");
            return;
        }
        try {
            transactionService.flagTransactionByAdmin(selected.getTransactionId(), reasonField.getText(), adminId);
            reasonField.clear();
            showSuccess("Transaction " + selected.getReferenceNumber() + " was flagged.");
            refresh();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Could not flag the transaction: " + e.getMessage());
        }
    }

    private void handleUnflag() {
        Transaction selected = flaggedTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a flagged transaction first.");
            return;
        }
        try {
            transactionService.unflagTransactionByAdmin(selected.getTransactionId(), adminId);
            showSuccess("The flag of " + selected.getReferenceNumber() + " was cleared.");
            refresh();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Could not clear the flag: " + e.getMessage());
        }
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(message);
    }

    private void showSuccess(String message) {
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText(message);
    }
}
