# Digital Wallet System

**Course:** SW301 – Object-Oriented Analysis and Design  
**Project:** Digital Wallet System  
**Team:** 122

## Project Overview

The Digital Wallet System is a Java-based application designed to provide users with a simple and secure way to manage digital money.

Users can create accounts, verify their identities, manage personal wallets, add and withdraw money, transfer funds to other users, view transaction history, and request refunds.

The system also provides administrative functions for managing user accounts, reviewing identity verification requests, handling refund requests, and monitoring suspicious transactions.

## Planned System Features
The following features represent the planned scope of the project.
Functional implementation is currently under development. The initial
application structure, shared UI foundation, and database initialization
have been prepared.

### User Management
- User registration and authentication.
- Identity verification.
- Profile viewing and updating.
- Password management.

### Wallet Management
- Automatic wallet creation after identity verification approval.
- Balance viewing.
- Money transfers between verified users.
- Balance validation.
- Transaction history and filtering.

### Payment Management
- Linking bank accounts and payment cards.
- Adding money to the wallet.
- Withdrawing money to a linked bank account.
- Payment transaction tracking.

### Refund Management
- Submitting refund requests.
- Reviewing refund requests.
- Approving or rejecting refund requests.
- Recording refund decisions.

### Administration
- Reviewing identity verification requests.
- Managing user account statuses.
- Monitoring suspicious transactions.
- Maintaining transaction and administrative audit logs.

### Security and Reliability
- Password hashing and salting.
- OTP-based authentication.
- Account locking after repeated failed login attempts.
- Atomic financial transactions.
- Financial and administrative activity logging.

## System Architecture

The application follows a **Layered Architecture** that separates the user interface, business logic, and database operations.

The main layers are:

- **Presentation Layer:** Handles user interaction and application views using Vaadin.
- **Service Layer:** Contains the application's business logic and validation.
- **Repository Layer:** Handles database operations using JDBC.
- **Model Layer:** Represents the main entities and data structures of the system.
- **Database Layer:** Manages SQLite database connections and initialization.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| Vaadin Flow | User interface |
| Spring Boot | Application framework |
| SQLite | Database management |
| JDBC | Database connectivity |
| Maven | Dependency management and build automation |

## Database Design

The system uses SQLite for persistent data storage.

The database includes the following main tables:

- Users
- Admins
- Wallets
- Transactions
- Bank Accounts
- Cards
- Identity Verifications
- Refund Requests
- Notifications
- Audit Logs
- OTP Verifications

Database tables and relationships are defined in `src/main/resources/schema.sql`.

Database tables are initialized automatically when the application starts.
Existing tables are not modified by CREATE TABLE IF NOT EXISTS. Database
schema changes may require recreating the local development database or
applying a database migration.

## Running the Application

### Prerequisites

- Java Development Kit (JDK) 21.
- Internet connection for downloading Maven dependencies during the first build.

### Clone the Repository

```bash
git clone https://github.com/zeko-03/SW301-Digital-Wallet-System.git
cd SW301-Digital-Wallet-System
```

### Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Open the application in your browser:

http://localhost:8080

### Compile the Application

```powershell
.\mvnw.cmd clean compile
```

## Project Structure

```text
src/
├── main/
│   ├── java/com/team122/digitalwallet/
│   │   ├── model/
│   │   ├── ui/
│   │   ├── service/
│   │   ├── repository/
│   │   └── database/
│   │
│   └── resources/
│       ├── application.properties
│       └── schema.sql
│
└── test/
```

## Project Status

The initial project structure, application setup, user interface foundation, and SQLite database initialization have been prepared.

The functional modules are currently under development.

## Course Project

Object-Oriented Analysis and Design – SW301  
Digital Wallet System – Project Idea 122  
Team 122