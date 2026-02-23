# Smart Banking System – JDBC CLI Edition (v1.0)

A transaction-safe CLI banking backend built using Java, JDBC, and MySQL.

## Short Description
Smart Banking System is a command-line banking application built with a layered architecture that separates presentation, service logic, data access, and persistence. The CLI drives user interaction, the service layer coordinates business rules, and repositories encapsulate SQL access to a MySQL database.

Operations are transaction-safe and implemented with explicit transaction boundaries. Deposits and withdrawals use atomic SQL updates and database constraints to ensure consistency under concurrent access. Withdrawals rely on a conditional update (`balance >= ?`) to prevent race conditions and overdrafts. The repository pattern keeps data access logic isolated and testable, while the database provides ACID guarantees for correctness and durability.

## Features
- Create account
- Deposit (concurrency-safe)
- Withdraw (atomic with conditional update)
- View balance
- View transaction history
- Environment-based configuration

## Architecture
```
CLI -> Service -> Repository -> MySQL
```

## Database Schema
The schema is defined in `schema.sql` and includes a foreign key relationship from `transactions.account_number` to `accounts.account_number`.

## Project Structure
```
.
├── exception
├── model
├── repository
├── service
├── util
├── Main.java
├── mysql-connector-j-8.4.0.jar
└── schema.sql
```

## Requirements
- Java 21+
- MySQL 8+

## Setup Instructions
1. Install MySQL.
2. Run `schema.sql` to create tables.
3. Set environment variables (Linux example):

```bash
export DB_URL="jdbc:mysql://localhost:3306/banking_system"
export DB_USER="bank_user"
export DB_PASSWORD="StrongPass123!"
```

4. Compile and run (classpath includes JDBC driver):

```bash
javac Main.java service/*.java repository/*.java model/*.java util/*.java exception/*.java
java -cp .:mysql-connector-j-8.4.0.jar Main
```

## Technical Highlights
- Manual transaction management for multi-step operations
- Conditional SQL updates to prevent race conditions
- Custom domain exceptions
- Separation of concerns across layers
- No hardcoded credentials

## Project Evolution
This is v1.0. Future versions will introduce a REST API while preserving the existing service and repository layers.
