package com.team122.digitalwallet.ui;

import com.team122.digitalwallet.service.AuditService;
import com.team122.digitalwallet.service.AuthService;
import com.team122.digitalwallet.service.BalanceLimitService;
import com.team122.digitalwallet.service.MockBankService;
import com.team122.digitalwallet.service.PaymentMethodService;
import com.team122.digitalwallet.service.RefundService;
import com.team122.digitalwallet.service.TopUpService;
import com.team122.digitalwallet.service.TransactionService;
import com.team122.digitalwallet.service.TransferService;
import com.team122.digitalwallet.service.WalletService;
import com.team122.digitalwallet.service.WithdrawalService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainLayout extends BorderPane {

    private final VBox navigation;
    private final StackPane contentArea;
    private final Label accountLabel;
    private final Button logoutButton;

    private final AuthService authService = new AuthService();

    private final AuditService auditService = new AuditService();
    private final WalletService walletService = new WalletService();
    private final BalanceLimitService balanceLimitService =
            new BalanceLimitService();

    private final TransactionService transactionService =
            new TransactionService(auditService);

    private final TransferService transferService =
            new TransferService(
                    walletService,
                    transactionService,
                    balanceLimitService,
                    auditService
            );

    private final PaymentMethodService paymentMethodService =
            new PaymentMethodService(authService::getCurrentUserId);

    private final MockBankService mockBankService =
            new MockBankService();

    private final TopUpService topUpService =
            new TopUpService(
                    paymentMethodService,
                    mockBankService,
                    walletService,
                    transactionService
            );

    private final WithdrawalService withdrawalService =
            new WithdrawalService(
                    paymentMethodService,
                    mockBankService,
                    walletService,
                    transactionService
            );

    private final RefundService refundService = new RefundService();

    public MainLayout() {

        setPrefSize(1000, 650);

        Label title = new Label("Digital Wallet System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        accountLabel = new Label("Not logged in");
        logoutButton = new Button("Logout");
        logoutButton.setVisible(false);
        logoutButton.setManaged(false);

        logoutButton.setOnAction(event -> logout());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                15,
                title,
                spacer,
                accountLabel,
                logoutButton
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15));

        navigation = new VBox(10);
        navigation.setPadding(new Insets(15));
        navigation.setPrefWidth(190);
        navigation.setStyle("-fx-background-color: #eeeeee;");

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));

        setTop(header);
        setLeft(navigation);
        setCenter(contentArea);

        showLogin();
    }

    private void showLogin() {

        navigation.getChildren().clear();

        accountLabel.setText("Not logged in");
        logoutButton.setVisible(false);
        logoutButton.setManaged(false);

        LoginView loginView = new LoginView(
                authService,
                this::showUserWorkspace,
                this::showAdminWorkspace
        );

        RegisterView registerView = new RegisterView();

        addNavigationButton("Login", loginView);
        addNavigationButton("Register", registerView);

        showPage(loginView);
    }

    private void showUserWorkspace() {

        Integer userId = authService.getCurrentUserId();

        if (userId == null) {
            showLogin();
            return;
        }

        navigation.getChildren().clear();

        accountLabel.setText("User ID: " + userId);
        logoutButton.setVisible(true);
        logoutButton.setManaged(true);

        addNavigationButton(
                "Dashboard",
                new DashboardView(
                        userId,
                        walletService,
                        transactionService,
                        balanceLimitService
                )
        );

        addNavigationButton(
                "Transfer",
                new TransferView(
                        userId,
                        transferService,
                        balanceLimitService
                )
        );

        addNavigationButton(
                "Transaction History",
                new HistoryView(
                        userId,
                        walletService,
                        transactionService,
                        balanceLimitService
                )
        );

        addNavigationButton(
                "Payment Methods",
                new PaymentMethodsView(paymentMethodService)
        );

        addNavigationButton(
                "Top Up",
                new TopUpView(
                        paymentMethodService,
                        topUpService
                )
        );

        addNavigationButton(
                "Withdraw",
                new WithdrawView(
                        paymentMethodService,
                        withdrawalService
                )
        );

        addNavigationButton(
                "My Refunds",
                new RefundView(refundService, userId)
        );

        addNavigationButton(
                "Identity Verification",
                new VerificationView(authService)
        );

        addNavigationButton(
                "My Profile",
                new ProfileView(authService)
        );

        addNavigationButton(
                "Account Management",
                new AccountManagementView(authService)
        );

        showPage(
                new DashboardView(
                        userId,
                        walletService,
                        transactionService,
                        balanceLimitService
                )
        );
    }

    private void showAdminWorkspace() {

        Integer adminId = authService.getCurrentAdminId();

        if (adminId == null) {
            showLogin();
            return;
        }

        navigation.getChildren().clear();

        accountLabel.setText("Admin ID: " + adminId);
        logoutButton.setVisible(true);
        logoutButton.setManaged(true);

        addNavigationButton(
                "Identity Verification Review",
                new IdentityReviewView(adminId)
        );

        addNavigationButton(
                "Refund Review",
                new RefundReviewView(refundService, adminId)
        );

        addNavigationButton(
                "Suspicious Transactions",
                new SuspiciousTransactionsView(
                        adminId,
                        transactionService,
                        balanceLimitService
                )
        );

        Label welcome = new Label(
                "Welcome, Admin.\nSelect a section from the navigation menu."
        );

        welcome.setStyle("-fx-font-size: 18px;");

        showPage(welcome);
    }

    private void addNavigationButton(
            String pageName,
            Node pageContent) {

        Button button = new Button(pageName);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> showPage(pageContent));

        navigation.getChildren().add(button);
    }

    public void showPage(Node pageContent) {

        contentArea.getChildren().setAll(pageContent);
    }

    private void logout() {

        authService.logout();
        showLogin();
    }
}
