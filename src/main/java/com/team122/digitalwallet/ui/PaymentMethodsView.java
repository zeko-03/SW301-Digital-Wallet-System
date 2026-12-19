package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.model.Card;
import com.team122.digitalwallet.service.PaymentMethodService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class PaymentMethodsView extends VBox {
    private final PaymentMethodService paymentMethodService;
    private final TableView<BankAccount> bankTable = new TableView<>();
    private final TableView<Card> cardTable = new TableView<>();
    private final Label message = new Label();
    public PaymentMethodsView(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
        setSpacing(10);
        setPadding(new Insets(10));
        Label title = new Label("Payment Methods");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> refresh());
        TabPane tabs = new TabPane(
                new Tab("Bank Accounts", buildBankPane()),
                new Tab("Cards", buildCardPane()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        getChildren().addAll(title, refresh, tabs, message);
        refresh();
    }
    private VBox buildBankPane() {
        TextField bankName = new TextField();
        bankName.setPromptText("Bank name");
        TextField accountNumber = new TextField();
        accountNumber.setPromptText("Account number (only last 4 digits are kept)");
        Button add = new Button("Add Bank Account");
        add.setOnAction(e -> {
            try {
                paymentMethodService.addBankAccount(
                        bankName.getText(), accountNumber.getText());
                bankName.clear();
                accountNumber.clear();
                showInfo("Bank account added.");
                refresh();
            } catch (Exception ex) {
                showError(ex);
            }
        });
        bankTable.getColumns().add(
                column("Bank", b -> b.getBankName()));

        bankTable.getColumns().add(
                column("Account", b -> b.getAccountNumberMasked()));

        bankTable.getColumns().add(
                column("Status", b -> b.getStatus()));
        Button activate = new Button("Activate");
        activate.setOnAction(e -> changeBankStatus(true));
        Button deactivate = new Button("Deactivate");
        deactivate.setOnAction(e -> changeBankStatus(false));
        return new VBox(8, new HBox(8, bankName, accountNumber, add),
                bankTable, new HBox(8, activate, deactivate));
    }
    private void changeBankStatus(boolean active) {
        BankAccount selected = bankTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a bank account first.");
            return;
        }
        try {
            paymentMethodService.setBankAccountActive(
                    selected.getBankAccountId(), active);
            refresh();
        } catch (Exception ex) {
            showError(ex);
        }
    }
    private VBox buildCardPane() {
        ComboBox<String> type = new ComboBox<>(
                FXCollections.observableArrayList("DEBIT", "CREDIT"));
        type.setValue("DEBIT");
        TextField number = new TextField();
        number.setPromptText("Card number (only last 4 digits are kept)");
        TextField expiry = new TextField();
        expiry.setPromptText("MM/yy");
        expiry.setPrefWidth(80);
        Button add = new Button("Add Card");
        add.setOnAction(e -> {
            try {
                paymentMethodService.addCard(
                        type.getValue(), number.getText(), expiry.getText());
                number.clear();
                expiry.clear();
                showInfo("Card added.");
                refresh();
            } catch (Exception ex) {
                showError(ex);
            }
        });
        cardTable.getColumns().add(
                column("Type", c -> c.getCardType()));

        cardTable.getColumns().add(
                column("Card", c -> c.getCardNumberMasked()));

        cardTable.getColumns().add(
                column("Expiry", c -> c.getExpiryDate()));

        cardTable.getColumns().add(
                column("Status", c -> c.getStatus()));
        Button activate = new Button("Activate");
        activate.setOnAction(e -> changeCardStatus(true));
        Button deactivate = new Button("Deactivate");
        deactivate.setOnAction(e -> changeCardStatus(false));
        return new VBox(8, new HBox(8, type, number, expiry, add),
                cardTable, new HBox(8, activate, deactivate));
    }
    private void changeCardStatus(boolean active) {
        Card selected = cardTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Select a card first.");
            return;
        }
        try {
            paymentMethodService.setCardActive(selected.getCardId(), active);
            refresh();
        } catch (Exception ex) {
            showError(ex);
        }
    }
    public void refresh() {
        try {
            bankTable.setItems(FXCollections.observableArrayList(
                    paymentMethodService.getMyBankAccounts()));
            cardTable.setItems(FXCollections.observableArrayList(
                    paymentMethodService.getMyCards()));
        } catch (Exception ex) {
            bankTable.getItems().clear();
            cardTable.getItems().clear();
            showError(ex);
        }
    }
    private <T> TableColumn<T, String> column(
            String title, java.util.function.Function<T, String> getter) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell ->
                new SimpleStringProperty(getter.apply(cell.getValue())));
        return col;
    }
    private void showInfo(String text) {
        message.setStyle("");
        message.setText(text);
    }
    private void showError(Exception ex) {
        message.setStyle("-fx-text-fill: #b00020;");
        message.setText(ex.getMessage());
    }
}