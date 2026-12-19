# Integration Contracts

## 1. Purpose

This document defines the shared architecture, module responsibilities, and integration rules of the Digital Wallet System.

All team members must follow this document to keep the implementation consistent.

## 2. Technology Stack

All members must use the same project technologies:

- Java 21
- JavaFX 21
- Maven
- SQLite
- JDBC
- VS Code
- Git and GitHub

The project is a Java desktop application.

Do not use:
- Spring Boot
- Vaadin
- React
- HTML
- FXML
- Additional UI frameworks

JavaFX interfaces must be written directly in Java.

## 3. System Architecture

The project follows a simple Layered Architecture:

1. UI Layer
2. Service Layer
3. Repository Layer
4. Model Layer
5. Database Layer

Main application flow:

`JavaFX UI -> Service -> Repository -> SQLite`

### Layer Responsibilities

**UI Layer**
- Displays information.
- Receives user input.
- Calls Service methods.
- Displays operation results.

**Service Layer**
- Contains business logic.
- Validates user operations.
- Coordinates repositories and other services.

**Repository Layer**
- Executes SQL statements.
- Reads and writes database records.
- Maps database rows to Model objects.

**Model Layer**
- Contains the application's main data classes.
- Represents database entities and domain information.

**Database Layer**
- Provides database connections.
- Initializes the database schema.

## 4. Project Structure

All members must follow the existing package structure:

```text
com.team122.digitalwallet
│
├── Application.java
│
├── database/
│   ├── DatabaseConnection.java
│   └── DatabaseInitializer.java
│
├── model/
│
├── repository/
│
├── service/
│
└── ui/
```

Do not create new architectural layers or package structures without team agreement.

## 5. Shared Project Components

These files are shared by the whole team.

### Application.java
- Main JavaFX application entry point.
- Initializes the database.
- Opens the main application window.

### MainLayout.java
- Provides the common application window.
- Contains the shared navigation.
- Provides `addPage(String pageName, Node pageContent)`.
- Provides `showPage(Node pageContent)`.

### DatabaseConnection.java
- Provides SQLite connections.
- Enables SQLite foreign key enforcement.

### DatabaseInitializer.java
- Reads `schema.sql`.
- Creates the database tables and indexes.

### schema.sql
- Defines the database tables, relationships, constraints, and indexes.
- Only Zeyad maintains the shared schema and coordinates schema changes.

### AuditService.java
- Shared service for recording user, admin, and system actions.
- Other modules should use it instead of directly inserting into audit_logs.

## 6. Module Responsibilities

### A. Authentication and User Management

**Responsible member: Retaj**

Models:
- User
- Admin
- IdentityVerification
- Notification

Repositories:
- UserRepository
- AdminRepository
- IdentityVerificationRepository
- NotificationRepository

Services:
- AuthService
- VerificationService
- ProfileService
- AccountManagementService
- NotificationService

Views:
- LoginView
- RegisterView
- VerificationView
- ProfileView
- AccountManagementView

Main responsibilities:
- User registration.
- User and admin login.
- Identity document submission and review.
- OTP authentication.
- Profile management.
- Password management.
- User account suspension, closure, and reactivation.
- Sending notifications.

### B. Wallet and Transactions

**Responsible member: Saif**

Models:
- Wallet
- Transaction

Repositories:
- WalletRepository
- TransactionRepository

Services:
- WalletService
- TransferService
- BalanceLimitService
- TransactionService

Views:
- DashboardView
- TransferView
- HistoryView
- SuspiciousTransactionsView

Main responsibilities:
- Wallet creation and balance management.
- Money transfers.
- Balance and limit validation.
- Transaction history.
- Suspicious transaction handling.

### C. Payment Methods

**Responsible member: Khaled**

Models:
- BankAccount
- Card

Repositories:
- BankAccountRepository
- CardRepository

Services:
- PaymentMethodService
- MockBankService
- TopUpService
- WithdrawalService

Views:
- PaymentMethodsView
- TopUpView
- WithdrawView

Main responsibilities:
- Linking and managing bank accounts and cards.
- Validating payment methods.
- Top-ups and withdrawals.
- Simulating external bank operations through MockBankService.

### D. Refund and Audit

**Responsible member: Zeyad**

Models:
- RefundRequest
- AuditLog

Repositories:
- RefundRequestRepository
- AuditLogRepository

Services:
- RefundService
- AuditService

Views:
- RefundView
- RefundReviewView

Main responsibilities:
- Submitting refund requests.
- Displaying refund requests.
- Reviewing refund requests.
- Approving and rejecting requests.
- Applying approved refunds with the Wallet and Transaction modules.
- Recording refund decisions and relevant system activities.

Zeyad also maintains the shared project foundation and coordinates integration.

## 7. JavaFX UI Rules

All team members must follow the same UI approach.

1. Use JavaFX controls directly in Java.
2. Do not use FXML.
3. Do not create separate application windows for individual modules.
4. All feature views must be JavaFX Nodes.
5. Views should extend simple JavaFX layouts such as VBox or BorderPane.
6. Add feature views to the shared MainLayout.

Example:

```java
mainLayout.addPage("Dashboard", new DashboardView());
```

Each member is responsible for the views assigned to their module.

Keep the UI simple and functional. Use standard JavaFX controls such as:

- Label
- Button
- TextField
- PasswordField
- TextArea
- TableView
- ComboBox
- Alert

Do not add extra UI libraries or complex styling.

## 8. Shared Service API Agreement

The following method signatures are the agreed interfaces between modules.

### A. TransactionService - Saif

```java
public Transaction findRefundableTransfer(
        Connection connection,
        int transactionId,
        int requesterUserId
) throws SQLException;

public Transaction executeRefund(
        Connection connection,
        int originalTransactionId,
        int requesterUserId
) throws SQLException;
```

Expected behavior:

`findRefundableTransfer`:
- Checks that the transaction exists.
- Checks that its type is TRANSFER.
- Checks that its status is COMPLETED.
- Checks that the requester owns the source wallet.
- Returns the Transaction when valid, otherwise null.

`executeRefund`:
- Debits the original recipient wallet.
- Credits the original sender wallet.
- Creates a new completed REFUND transaction.
- Prevents duplicate successful refunds.
- Uses the supplied Connection.
- Returns the created Transaction or null.

Important:
- These methods must use the supplied Connection.
- They must not close, commit, or rollback the supplied Connection.
- The calling RefundService manages the complete database transaction.

### B. AuthService - Retaj

```java
public Integer getCurrentUserId();

public Integer getCurrentAdminId();
```

Expected behavior:
- Return the currently authenticated user ID.
- Return the currently authenticated admin ID.
- Return null when the corresponding actor is not authenticated.

### C. NotificationService - Retaj

```java
public boolean sendNotification(
        int userId,
        Integer transactionId,
        String channel,
        String message
) throws SQLException;
```

Expected behavior:
- Store and send notifications using the existing notification implementation.
- Use channels supported by the database schema.
- Return true when successful and false when unsuccessful.

Notifications related to a financial operation should be sent after the financial database transaction commits.

### D. AuditService - Zeyad

```java
public boolean recordUserAction(
        int userId,
        Integer targetUserId,
        Integer transactionId,
        Integer refundRequestId,
        String action,
        String details
) throws SQLException;

public boolean recordAdminAction(
        int adminId,
        Integer targetUserId,
        Integer transactionId,
        Integer refundRequestId,
        String action,
        String details
) throws SQLException;

public boolean recordSystemAction(
        Integer targetUserId,
        Integer transactionId,
        Integer refundRequestId,
        String action,
        String details
) throws SQLException;
```

Connection overloads are also provided for operations that must share an existing database transaction.

## 9. Database and Financial Rules

1. All modules must use the shared `schema.sql`.
2. Do not independently create or modify shared database tables.
3. Use PreparedStatement for SQL operations.
4. Repositories must not contain business logic.
5. Services must coordinate repository operations.
6. Monetary values are stored in integer minor units in the database.
7. Do not use float or double for financial calculations.
8. Financial operations must be atomic.
9. A financial operation must not partially update wallet balances.
10. Refund approval, wallet updates, transaction creation, refund status update, and audit logging must participate in the same database transaction.

When a method receives an existing Connection:
- Do not open another connection for that operation.
- Do not close the supplied connection.
- Do not commit or rollback it.
- Let the calling Service manage commit and rollback.

## 10. Integration Rules

1. UI classes must call Services instead of executing SQL directly.
2. Services must use Repositories for database operations.
3. Do not directly modify another member's module.
4. Use the agreed shared method signatures.
5. Notify the team before changing a shared Model or Service API.
6. Do not create duplicate versions of shared components.
7. Keep code simple and understandable.
8. Do not add frameworks, design patterns, or extra dependencies without agreement.

## 11. Git Workflow

The `main` branch is the shared stable foundation.

Each member must work on a separate feature branch created from the latest main.

Suggested branches:

- Retaj: feature/auth-user-management
- Saif: feature/wallet-transactions
- Khaled: feature/payment-methods
- Zeyad: feature/refund-audit

Rules:

1. Do not work directly on main.
2. Pull the latest main before starting new work.
3. Work only on assigned module files.
4. Commit changes with clear messages.
5. Push the feature branch to GitHub.
6. Create a Pull Request into main.
7. Coordinate shared file changes before merging.

## 12. Implementation Status

This document defines the agreed architecture and module integration contracts.

It does not mean all listed features have already been implemented.

A feature is considered complete only after its implementation has been integrated and verified in the running application.
