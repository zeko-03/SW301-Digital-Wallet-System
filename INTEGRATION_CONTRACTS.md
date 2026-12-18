# Integration Contracts

## 1. Purpose

This document defines the module responsibilities and integration dependencies of the Digital Wallet System.

The goal is to keep the modules consistent and make sure that the UI, services, repositories, and database work together correctly.

## 2. System Architecture

The system follows a Layered Architecture:

- **UI Layer:** Handles user interaction and displays information.
- **Service Layer:** Contains application logic and coordinates operations.
- **Repository Layer:** Handles database operations.
- **Model Layer:** Contains the system's domain objects.
- **Database Layer:** Manages SQLite connections and initialization.

Main application flow:

`UI → Service → Repository → Database`

Models are shared between the layers when needed.

## 3. Module Responsibilities

### A. Authentication and User Management

**Responsible member:** Retaj

**Models**
- User
- Admin
- IdentityVerification
- Notification

**Repositories**
- UserRepository
- AdminRepository
- IdentityVerificationRepository
- NotificationRepository

**Services**
- AuthService
- VerificationService
- ProfileService
- AccountManagementService
- NotificationService

**Views**
- LoginView
- RegisterView
- VerificationView
- ProfileView
- AccountManagementView

**Main responsibilities**
- User registration.
- Identity document submission and verification.
- User and admin authentication.
- Profile management.
- User account suspension, closure, and reactivation.
- Creating notifications for relevant system events.

### B. Wallet and Transactions

**Responsible member:** Saif

**Models**
- Wallet
- Transaction

**Repositories**
- WalletRepository
- TransactionRepository

**Services**
- WalletService
- TransferService
- BalanceLimitService
- TransactionService

**Views**
- DashboardView
- TransferView
- HistoryView
- SuspiciousTransactionsView

**Main responsibilities**
- Wallet creation and balance management.
- Money transfers between users.
- Balance and transaction limit validation.
- Transaction history.
- Suspicious transaction handling.

### C. Payment Methods

**Responsible member:** Khaled

**Models**
- BankAccount
- Card

**Repositories**
- BankAccountRepository
- CardRepository

**Services**
- PaymentMethodService
- MockBankService
- TopUpService
- WithdrawalService

**Views**
- PaymentMethodsView
- TopUpView
- WithdrawView

**Main responsibilities**
- Linking and managing bank accounts and cards.
- Validating payment methods.
- Wallet top-ups.
- Wallet withdrawals.
- Simulating external bank responses through MockBankService.

### D. Refund and Audit

**Responsible member:** Zeyad

**Models**
- RefundRequest
- AuditLog

**Repositories**
- RefundRequestRepository
- AuditLogRepository

**Services**
- RefundService
- AuditService

**Views**
- RefundView
- RefundReviewView

**Main responsibilities**
- Submitting refund requests.
- Reviewing refund requests.
- Applying approved refunds.
- Recording relevant system and administrative actions in the audit log.
- Maintaining the shared project foundation and integrating the modules.

## 4. Cross-Module Dependencies

Some operations require more than one module.

| Operation | Main module | Required collaboration |
|---|---|---|
| Identity verification approval | User Management | WalletService creates the user's wallet after approval. |
| Money transfer | Wallet and Transactions | Uses wallet and transaction repositories, and may require notifications and audit logging. |
| Top-up | Payment Methods | Uses wallet services and transaction handling. |
| Withdrawal | Payment Methods | Uses wallet services and transaction handling. |
| Refund approval | Refund and Audit | Uses wallet operations and the original transaction information. |
| User notifications | User Management | NotificationService is shared by modules that need to notify users. |

## 5. Shared Project Components

The following components are shared across the project:

- `Application.java`: Spring Boot application entry point.
- `MainLayout.java`: Common application layout and navigation.
- `DatabaseConnection.java`: Provides SQLite database connections.
- `DatabaseInitializer.java`: Initializes database tables from `schema.sql`.
- `schema.sql`: Defines the database structure.
- `NotificationService.java`: Provides notification functionality to other modules.
- `AuditService.java`: Records relevant system activities.

## 6. Integration Rules

1. UI classes must call services instead of executing SQL queries directly.
2. Services must use repositories for database operations.
3. Repositories are responsible for database access and SQL queries.
4. Modules should not directly modify another module's database tables.
5. Cross-module operations must use the responsible module's service.
6. Shared class changes must be communicated before implementation.
7. Service method signatures and required parameters must be agreed upon before dependent modules implement calls to those methods.
8. Monetary operations must preserve balance consistency and must not partially apply a transfer or refund.

## 7. Service API Agreement

Before implementing a cross-module dependency, the involved members must agree on:

- The service method name.
- The required parameters.
- The return type.
- How errors or rejected operations are reported.
- Whether the operation requires a database transaction.

The agreed method signatures should be recorded here before dependent modules use them.

## 8. Current Implementation Status

This document describes the planned module boundaries and integration responsibilities.

It does not mean that all listed features or cross-module operations are already implemented. Each module must be implemented and tested before it is considered complete.