# Wallet & Transactions — Integration Note (Saif)

## Creating the services

```java
AuditService auditService = new AuditService();            // Zeyad's shared service
WalletService walletService = new WalletService();
BalanceLimitService balanceLimitService = new BalanceLimitService();
TransactionService transactionService = new TransactionService(auditService);
TransferService transferService = new TransferService(
        walletService, transactionService, balanceLimitService, auditService);
```

## Adding the views to MainLayout (after login)

The views receive the logged-in user's ID (or admin's ID) in their constructor, so they should be
created after login using `AuthService.getCurrentUserId()` / `getCurrentAdminId()`.

```java
int userId = authService.getCurrentUserId();
mainLayout.addPage("Dashboard", new DashboardView(userId, walletService, transactionService, balanceLimitService));
mainLayout.addPage("Transfer", new TransferView(userId, transferService, balanceLimitService));
mainLayout.addPage("History", new HistoryView(userId, walletService, transactionService, balanceLimitService));

// Admin only
int adminId = authService.getCurrentAdminId();
mainLayout.addPage("Suspicious Transactions",
        new SuspiciousTransactionsView(adminId, transactionService, balanceLimitService));
```

`DashboardView.refresh()` and `SuspiciousTransactionsView.refresh()` are public, so they can be
called when the page is shown again.

## Public APIs for other modules

### For Zeyad — Refund (agreed signatures, unchanged)

```java
public Transaction findRefundableTransfer(Connection connection, int transactionId, int requesterUserId) throws SQLException;
public Transaction executeRefund(Connection connection, int originalTransactionId, int requesterUserId) throws SQLException;
```

- Both only use the supplied Connection; they never open, close, commit or roll it back.
- `executeRefund` debits the original recipient, credits the original sender, inserts a COMPLETED
  REFUND transaction (source = original recipient, destination = original sender), and changes the
  original transfer's status from COMPLETED to **REVERSED**. Because `findRefundableTransfer`
  requires COMPLETED, a transfer can never be refunded twice.
- **Returns null → nothing was written.** It returns null when the transfer is not refundable, a
  wallet is not ACTIVE, or the original recipient no longer has enough balance.
- **Throws SQLException → money may already have moved, so RefundService must roll back.**

### For Retaj — Wallet creation after identity approval

```java
public Wallet createWallet(int userId, Connection connection) throws SQLException;   // WalletService
```

Uses the caller's connection so approval and wallet creation commit together. Creates a wallet with
balance 0, EGP, ACTIVE. Throws `IllegalStateException` if the user already has a wallet.

### For Khaled — Top-up / Withdrawal

```java
// WalletService — inside the caller's database transaction
public boolean credit(int walletId, long amountMinorUnits, Connection connection) throws SQLException;
public boolean debit(int walletId, long amountMinorUnits, Connection connection) throws SQLException;
public Wallet getWalletByUserId(int userId) throws SQLException;

// TransactionService — records a transaction with a unique reference number
public Transaction createTransaction(Integer sourceWalletId, Integer destinationWalletId,
        Integer bankAccountId, Integer cardId, long amountMinorUnits,
        String type, String status, Connection connection) throws SQLException;
```

- `debit` returns false (and changes nothing) if the balance is too low or the wallet is not ACTIVE.
- `credit` returns false if the wallet does not exist or is not ACTIVE.
- For TOP_UP: source = null, destination = wallet, and exactly one of bank/card.
  For WITHDRAWAL: source = wallet, destination = null, bank account set, card = null.

## Dependencies on other modules

| Needed | From | Status |
|---|---|---|
| `AuditService` (connection overloads) | Zeyad | Implemented on `feature/refund-audit`; this branch compiles once that is merged into `main`. |
| `AuthService.getCurrentUserId()` / `getCurrentAdminId()` | Retaj | Not implemented yet — needed only to construct the views. |
| `NotificationService.sendNotification(...)` | Retaj | Not implemented yet — transfer notifications are **not sent yet**. Marked in `TransferService` where they will be called (after commit). |

## Design notes

- Recipient lookup (`WalletRepository.getWalletOfVerifiedUser`) reads the `users` table (email or
  phone, `account_status = ACTIVE`, `verification_status = APPROVED`) without modifying it.
- Limits (in `BalanceLimitService`): 50,000 EGP per transfer, 100,000 EGP per day.
- Automatic suspicious rules (in `TransactionService`): transfer ≥ 20,000 EGP; 5 or more transfers
  within 10 minutes; transfer ≥ 5,000 EGP from a wallet created less than 24 hours ago. System flags
  have no admin ID; admins can flag and clear flags manually.
- Dates are stored by SQLite in UTC.
