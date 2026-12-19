package com.team122.digitalwallet.ui;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.service.BalanceLimitService;
import com.team122.digitalwallet.service.TransactionService;
import com.team122.digitalwallet.service.WalletService;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class HistoryView extends VBox {

    private static final String ALL = "All";

    private final int userId;
    private final WalletService walletService;
    private final TransactionService transactionService;
    private final BalanceLimitService balanceLimitService;

    private final ComboBox<String> directionBox = new ComboBox<>();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final DatePicker fromDatePicker = new DatePicker();
    private final DatePicker toDatePicker = new DatePicker();
    private final TableView<Transaction> table = new TableView<>();
    private final Label messageLabel = new Label();

    private Integer walletId;

    public HistoryView(int userId, WalletService walletService, TransactionService transactionService,
                       BalanceLimitService balanceLimitService) {
        this.userId = userId;
        this.walletService = walletService;
        this.transactionService = transactionService;
        this.balanceLimitService = balanceLimitService;

        setPadding(new Insets(20));
        setSpacing(10);

        Label title = new Label("Transaction History");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        directionBox.getItems().addAll(ALL, "SENT", "RECEIVED");
        typeBox.getItems().addAll(ALL, "TRANSFER", "TOP_UP", "WITHDRAWAL", "REFUND");
        statusBox.getItems().addAll(ALL, "COMPLETED", "PENDING", "FAILED", "REVERSED");
        fromDatePicker.setPromptText("From");
        toDatePicker.setPromptText("To");
        resetFilterControls();

        Button applyButton = new Button("Apply");
        applyButton.setOnAction(event -> loadHistory());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(event -> {
            resetFilterControls();
            loadHistory();
        });

        HBox filters = new HBox(8, new Label("Direction"), directionBox, new Label("Type"), typeBox,
                new Label("Status"), statusBox);
        HBox dateFilters = new HBox(8, new Label("From"), fromDatePicker, new Label("To"), toDatePicker,
                applyButton, clearButton);

        buildTable();

        getChildren().addAll(title, filters, dateFilters, table, messageLabel);

        loadHistory();
    }

    private void resetFilterControls() {
        directionBox.setValue(ALL);
        typeBox.setValue(ALL);
        statusBox.setValue(ALL);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
    }

    private void buildTable() {
        TableColumn<Transaction, String> referenceColumn = new TableColumn<>("Reference");
        referenceColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReferenceNumber()));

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

        TableColumn<Transaction, String> suspiciousColumn = new TableColumn<>("Flagged");
        suspiciousColumn.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isSuspicious() ? "Yes" : ""));

        table.getColumns().add(referenceColumn);
        table.getColumns().add(dateColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(directionColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(statusColumn);
        table.getColumns().add(suspiciousColumn);
        table.setPlaceholder(new Label("No transactions found."));
    }

    private String directionOf(Transaction transaction) {
        if (walletId != null && walletId.equals(transaction.getSourceWalletId())) {
            return "Sent";
        }
        return "Received";
    }

    private String filterValue(ComboBox<String> box) {
        String value = box.getValue();
        return (value == null || ALL.equals(value)) ? null : value;
    }

    private void loadHistory() {
        messageLabel.setText("");
        try {
            Wallet wallet = walletService.getWalletByUserId(userId);
            if (wallet == null) {
                walletId = null;
                table.getItems().clear();
                messageLabel.setText("You do not have a wallet yet.");
                return;
            }
            walletId = wallet.getWalletId();

            LocalDate from = fromDatePicker.getValue();
            LocalDate to = toDatePicker.getValue();

            List<Transaction> transactions = transactionService.getFilteredHistory(userId,
                    filterValue(directionBox), filterValue(typeBox), filterValue(statusBox), from, to);

            table.getItems().setAll(transactions);
            messageLabel.setText(transactions.size() + " transaction(s).");
        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        } catch (SQLException e) {
            messageLabel.setText("Could not load the history: " + e.getMessage());
        }
    }
}
