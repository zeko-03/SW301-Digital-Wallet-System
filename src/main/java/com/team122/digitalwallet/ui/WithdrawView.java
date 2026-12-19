package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.service.MockBankService;
import com.team122.digitalwallet.service.PaymentMethodService;
import com.team122.digitalwallet.service.WithdrawalService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.math.BigDecimal;

public class WithdrawView extends VBox {
    private final PaymentMethodService paymentMethodService;
    private final WithdrawalService withdrawalService;
    private final ComboBox<BankAccount> bankAccount = new ComboBox<>();
    private final TextField amount = new TextField();
    private final Label message = new Label();
    public WithdrawView(PaymentMethodService paymentMethodService,
                        WithdrawalService withdrawalService) {
        this.paymentMethodService = paymentMethodService;
        this.withdrawalService = withdrawalService;
        setSpacing(10);
        setPadding(new Insets(10));
        Label title = new Label("Withdraw from Wallet");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        amount.setPromptText("Amount (EGP)");
        amount.setMaxWidth(200);
        Button withdraw = new Button("Withdraw");
        withdraw.setOnAction(e -> submit());
        Button reload = new Button("Reload bank accounts");
        reload.setOnAction(e -> loadAccounts());
        getChildren().addAll(title, new Label("Bank account"), bankAccount,
                amount, withdraw, reload, message);
        loadAccounts();
    }
    private void loadAccounts() {
        try {
            bankAccount.setItems(FXCollections.observableArrayList(
                    paymentMethodService.getMyActiveBankAccounts()));
            bankAccount.getSelectionModel().clearSelection();
        } catch (Exception ex) {
            bankAccount.getItems().clear();
            showError(ex.getMessage());
        }
    }
    private void submit() {
        try {
            BankAccount selected = bankAccount.getValue();
            if (selected == null) {
                showError("Select a bank account.");
                return;
            }
            BigDecimal value = new BigDecimal(amount.getText().trim());
            MockBankService.Result result =
                    withdrawalService.authorizeWithdrawalToBankAccount(
                            selected.getBankAccountId(), value);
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