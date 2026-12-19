package com.team122.digitalwallet.ui;

import java.sql.SQLException;
import java.util.List;

import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.service.BalanceLimitService;
import com.team122.digitalwallet.service.TransactionService;
import com.team122.digitalwallet.service.WalletService;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class DashboardView extends VBox {

    private static final int RECENT_COUNT = 5;

    private final int userId;
    private final WalletService walletService;
    private final TransactionService transactionService;
    private final BalanceLimitService balanceLimitService;

    private final Label balanceLabel = new Label();
    private final Label walletStatusLabel = new Label();
    private final Label messageLabel = new Label();
    private final TableView<Transaction> recentTable = new TableView<>();

    private Integer walletId;

    public DashboardView(int userId, WalletService walletService, TransactionService transactionService,
                         BalanceLimitService balanceLimitService) {
        this.userId = userId;
        this.walletService = walletService;
        this.transactionService = transactionService;
        this.balanceLimitService = balanceLimitService;

        setPadding(new Insets(20));
        setSpacing(12);

        Label title = new Label("Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        balanceLabel.setStyle("-fx-font-size: 18px;");

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> refresh());

        buildTable();

        getChildren().addAll(title, balanceLabel, walletStatusLabel, refreshButton,
                new Label("Recent transactions"), recentTable, messageLabel);

        refresh();
    }

    private void buildTable() {
        TableColumn<Transaction, String> dateColumn = new TableColumn<>("Date (UTC)");
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCreatedAt()));

        TableColumn<Transaction, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));

        TableColumn<Transaction, String> directionColumn = new TableColumn<>("Direction");
        directionColumn.setCellValueFactory(data -> new SimpleStringProperty(directionOf(data.getValue())));

        TableColumn<Transaction, String> amountColumn = new TableColumn<>("Amount (EGP)");
        amountColumn.setCellValueFactory(data -> new SimpleStringProperty(
                balanceLimitService.formatMinorUnits(data.getValue().getAmountMinorUnits())));

        TableColumn<Transaction, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        recentTable.getColumns().add(dateColumn);
        recentTable.getColumns().add(typeColumn);
        recentTable.getColumns().add(directionColumn);
        recentTable.getColumns().add(amountColumn);
        recentTable.getColumns().add(statusColumn);
        recentTable.setPrefHeight(220);
        recentTable.setPlaceholder(new Label("No transactions yet."));
    }

    private String directionOf(Transaction transaction) {
        if (walletId != null && walletId.equals(transaction.getSourceWalletId())) {
            return "Sent";
        }
        return "Received";
    }

    public void refresh() {
        messageLabel.setText("");
        try {
            Wallet wallet = walletService.getWalletByUserId(userId);
            if (wallet == null) {
                walletId = null;
                balanceLabel.setText("Balance: -");
                walletStatusLabel.setText("You do not have a wallet yet. It is created after your identity is verified.");
                recentTable.getItems().clear();
                return;
            }

            walletId = wallet.getWalletId();
            balanceLabel.setText("Balance: " + balanceLimitService.formatMinorUnits(wallet.getBalanceInMinorUnits())
                    + " " + wallet.getCurrency());
            walletStatusLabel.setText("Wallet status: " + wallet.getStatus());

            List<Transaction> recent = transactionService.getHistory(userId, RECENT_COUNT);
            recentTable.getItems().setAll(recent);
        } catch (SQLException e) {
            messageLabel.setText("Could not load your wallet: " + e.getMessage());
        }
    }
}
