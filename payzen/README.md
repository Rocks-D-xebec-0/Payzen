# Payzen — Digital Wallet API

A RESTful digital wallet backend built with Spring Boot and PostgreSQL. Supports user accounts, wallets, and transactions (deposits, withdrawals, transfers).

## Tech Stack

- Java 21
- Spring Boot 4.0.6
- Spring Data JPA + Hibernate
- PostgreSQL
- Lombok
- Swagger / OpenAPI (springdoc)

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the included `mvnw` wrapper)
- A running PostgreSQL instance (e.g. [Neon](https://neon.tech))

### Environment Variables

Copy `.env.example` to `.env` and fill in your database credentials:

```
DB_URL=jdbc:postgresql://<host>/<db>?sslmode=require
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
```

> Spring Boot does not load `.env` files automatically. Set these as system environment variables or configure them in your IDE run configuration.

**IntelliJ:** Run > Edit Configurations > Environment variables

**Terminal (Windows):**
```powershell
$env:DB_URL="jdbc:postgresql://..."
$env:DB_USERNAME="..."
$env:DB_PASSWORD="..."
```

### Run

```bash
./mvnw spring-boot:run
```

### Build

```bash
./mvnw clean package -DskipTests
```

### Test

```bash
./mvnw test
```

## API Reference

Swagger UI is available at `http://localhost:8080/swagger-ui.html` once the app is running.

### Users

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/users` | Create a new user |
| `GET` | `/api/users/{id}` | Get user by ID |
| `GET` | `/api/users` | List all users |

**Create user request:**
```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "secret123"
}
```

### Wallets

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/wallets` | Create a wallet for a user |
| `GET` | `/api/wallets/{id}` | Get wallet by ID |
| `GET` | `/api/wallets/user/{userId}` | Get wallet by user ID |

**Create wallet request:**
```json
{
  "currency": "USD",
  "userId": "uuid-of-user"
}
```

### Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/transactions` | Create a transaction |
| `GET` | `/api/transactions/{id}` | Get transaction by ID |
| `GET` | `/api/transactions/wallet/{walletId}` | List all transactions for a wallet |
| `GET` | `/api/transactions/wallet/{walletId}/status/{status}` | Filter by status |
| `GET` | `/api/transactions/wallet/{walletId}/type/{type}` | Filter by type |

**Create transaction request:**
```json
{
  "type": "DEPOSIT",
  "description": "Initial deposit",
  "amount": 100.00,
  "walletId": "uuid-of-wallet"
}
```

**Transaction types:** `DEPOSIT` · `WITHDRAWAL` · `TRANSFER`

**Transaction statuses:** `PENDING` · `COMPLETED` · `FAILED` · `CANCELLED`

## Domain Model

```
User (1) ──── (1) Wallet (1) ──── (N) Transaction
```

- Each user has exactly one wallet
- Balance is updated atomically on each transaction
- Withdrawals and transfers fail with `422` if the balance is insufficient

## Error Responses

All errors return a consistent JSON body:

```json
{
  "status": 404,
  "message": "User not found",
  "timestamp": "2025-05-04T10:30:00"
}
```

| Status | Cause |
|--------|-------|
| `400` | Validation error |
| `404` | Resource not found |
| `409` | Email or wallet already exists |
| `422` | Insufficient funds |
| `500` | Unexpected server error |

## Project Structure

```
src/main/java/com/wallet/payzen/
├── controller/       # REST endpoints
├── services/         # Business logic
├── repositories/     # Spring Data JPA interfaces
├── entity/           # JPA entities
├── dto/
│   ├── request/      # Input DTOs
│   └── response/     # Output DTOs
├── mapper/           # DTO <-> Entity converters
├── enums/            # TransactionType, TransactionStatus
└── erros/            # Custom exceptions + GlobalExceptionHandler
```
