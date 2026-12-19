package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.model.Card;
import com.team122.digitalwallet.service.MockBankService;
import com.team122.digitalwallet.service.PaymentMethodService;
import com.team122.digitalwallet.service.TopUpService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.math.BigDecimal;

public class TopUpView extends VBox {
    private static final String BANK = "Bank account";
    private static final String CARD = "Card";
    private final PaymentMethodService paymentMethodService;
    private final TopUpService topUpService;
    private final ComboBox<String> sourceType = new ComboBox<>(
            FXCollections.observableArrayList(BANK, CARD));
    private final ComboBox<Object> method = new ComboBox<>();
    private final TextField amount = new TextField();
    private final Label message = new Label();
    public TopUpView(PaymentMethodService paymentMethodService,
                     TopUpService topUpService) {
        this.paymentMethodService = paymentMethodService;
        this.topUpService = topUpService;
        setSpacing(10);
        setPadding(new Insets(10));
        Label title = new Label("Top Up Wallet");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        sourceType.setValue(BANK);
        sourceType.setOnAction(e -> loadMethods());
        amount.setPromptText("Amount (EGP)");
        amount.setMaxWidth(200);
        Button topUp = new Button("Top Up");
        topUp.setOnAction(e -> submit());
        Button reload = new Button("Reload payment methods");
        reload.setOnAction(e -> loadMethods());
        getChildren().addAll(title, new Label("Source"), sourceType,
                new Label("Payment method"), method, amount, topUp, reload,
                message);
        loadMethods();
    }
    private void loadMethods() {
        try {
            if (BANK.equals(sourceType.getValue())) {
                method.setItems(FXCollections.observableArrayList(
                        paymentMethodService.getMyActiveBankAccounts()));
            } else {
                method.setItems(FXCollections.observableArrayList(
                        paymentMethodService.getMyActiveCards()));
            }
            method.getSelectionModel().clearSelection();
        } catch (Exception ex) {
            method.getItems().clear();
            showError(ex.getMessage());
        }
    }
    private void submit() {
        try {
            Object selected = method.getValue();
            if (selected == null) {
                showError("Select a payment method.");
                return;
            }
            BigDecimal value = new BigDecimal(amount.getText().trim());
            MockBankService.Result result;
            if (selected instanceof BankAccount account) {
                result = topUpService.authorizeTopUpFromBankAccount(
                        account.getBankAccountId(), value);
            } else {
                result = topUpService.authorizeTopUpFromCard(
                        ((Card) selected).getCardId(), value);
            }
            if (result.isSuccess()) {
                message.setStyle("");
                message.setText(result.getMessage()
                        + " Wallet balance is not updated yet: "
                        + "wallet integration is pending.");
            } else {
                showError(result.getMessage());
            }
        } catch (NumberFormatException ex) {
            showError("Enter a valid amount.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }
    private void showError(String text) {
        message.setStyle("-fx-text-fill: #b00020;");
        message.setText(text);
    }
}