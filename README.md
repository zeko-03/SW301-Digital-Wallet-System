# Digital Wallet System

**Course:** SW301 - Object-Oriented Analysis and Design\
**Project:** Digital Wallet System\
**Project Idea:** 122\
**Team:** 122

## 1. Project Overview

The Digital Wallet System is a Java desktop application that allows users to manage digital money through personal wallets.

Users can register, verify their identities, add and withdraw money, transfer funds, view transaction history, and request refunds.

Administrators can manage user accounts, review identity verification requests, handle refund requests, and monitor suspicious transactions.

## 2. Main Features

### User Management
- User registration and login.
- Identity verification.
- Profile management.
- Password management.
- OTP authentication.

### Wallet and Transactions
- Wallet creation after identity verification approval.
- Balance viewing and validation.
- Transfers between users.
- Transaction history.

### Payment Methods
- Linking bank accounts and cards.
- Wallet top-ups.
- Wallet withdrawals.
- Mock bank operations.

### Refund Management
- Submitting refund requests.
- Reviewing refund requests.
- Approving or rejecting requests.
- Recording refund decisions.

### Administration
- Reviewing identity verification requests.
- Managing user account statuses.
- Monitoring suspicious transactions.
- Recording administrative actions.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| JavaFX | Desktop user interface |
| SQLite | Database management |
| JDBC | Database connectivity |
| Maven | Dependency management |
| Git and GitHub | Version control |

The application uses JavaFX controls directly in Java code. It does not use FXML, React, HTML, or a web-based interface.

## 4. System Architecture

The application follows a simple Layered Architecture.

- **UI Layer:** Handles user interaction using JavaFX.
- **Service Layer:** Contains application logic and validation.
- **Repository Layer:** Executes database operations using JDBC.
- **Model Layer:** Represents the system entities.
- **Database Layer:** Manages database connections and initialization.

Main application flow:

`JavaFX UI -> Service -> Repository -> SQLite Database`

Models are shared between layers when needed.

## 5. Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/team122/digitalwallet/
    │       ├── Application.java
    │       ├── database/
    │       ├── model/
    │       ├── repository/
    │       ├── service/
    │       └── ui/
    │
    └── resources/
        └── schema.sql
```

## 6. Database

The application uses SQLite for persistent data storage.

The database contains these main tables:

- Users
- Admins
- Wallets
- Bank Accounts
- Cards
- Identity Verifications
- Transactions
- Refund Requests
- Notifications
- Audit Logs
- OTP Verifications

The database schema is defined in:

`src/main/resources/schema.sql`

The database is initialized automatically when the application starts.

The local database file is stored at:

`data/digital_wallet.db`

Local database files are excluded from Git.

**Important:** `CREATE TABLE IF NOT EXISTS` does not modify existing tables. If the schema changes during development, the local database may need to be recreated after backing up any important data.

## 7. Running the Application

### Requirements

- JDK 21.
- Visual Studio Code.
- Git.
- Internet connection for downloading Maven dependencies during the first build.

The project includes Maven Wrapper, so a separate Maven installation is not required.

### Clone the Repository

```bash
git clone https://github.com/zeko-03/SW301-Digital-Wallet-System.git

cd SW301-Digital-Wallet-System
```

### Run on Windows

```powershell
.\mvnw.cmd clean javafx:run
```

### Compile the Application

```powershell
.\mvnw.cmd clean compile
```

The application opens as a desktop window.

## 8. Team Responsibilities

| Member | Module |
|---|---|
| Retaj | Authentication and User Management |
| Saif | Wallet and Transactions |
| Khaled | Payment Methods |
| Zeyad | Refund and Audit, Shared Project Foundation |

Detailed responsibilities and integration rules are documented in `INTEGRATION_CONTRACTS.md`.

## 9. Development Rules

- Use Java 21.
- Use JavaFX controls directly in Java code.
- Keep the implementation simple and understandable.
- Follow the existing package structure.
- Use JDBC and PreparedStatement for database operations.
- UI classes must call Services instead of executing SQL directly.
- Services must use Repositories for database operations.
- Do not modify another member's module without coordination.
- Use the agreed shared method signatures.
- Financial operations must preserve database consistency.

Do not add additional frameworks, libraries, or design patterns unless the team agrees that they are necessary.

## 10. Project Status

The shared JavaFX application foundation and SQLite initialization are prepared.

The functional modules are being implemented by the team.

---

**SW301 - Object-Oriented Analysis and Design**\
**Digital Wallet System - Project Idea 122**\
**Team 122**
