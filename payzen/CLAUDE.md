# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run

# Run tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=PayzenApplicationTests

# Skip tests during build
./mvnw clean package -DskipTests
```

## Stack

- Java 21, Spring Boot 4.0.6
- Spring Data JPA + PostgreSQL
- Lombok (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` on all entities)

## Architecture

The project is a digital wallet REST API. The intended layer structure (all packages under `com.wallet.payzen`):

| Package | Role |
|---|---|
| `entity` | JPA entities + enums |
| `repositories` | Spring Data JPA interfaces |
| `services` | Business logic |
| `controller` | REST endpoints |
| `dto` | Request/response DTOs |
| `erros` | Exception handling (note: directory is named `erros`) |

## Domain Model

```
User (1) ──── (1) Wallet (1) ──── (N) Transaction
```

- `Wallet` owns the `User` FK (`user_id` column). `User` has `@OneToOne(mappedBy = "user")`.
- `Transaction` owns the `Wallet` FK (`wallet_id` column). `Wallet` has `@OneToMany(mappedBy = "wallet")`.
- All IDs are `UUID` with `GenerationType.UUID`.
- Monetary values use `BigDecimal` (never `double`/`float`).
- `Transaction.type` → `TransactionType` enum: `DEPOSIT`, `WITHDRAWAL`, `TRANSFER`
- `Transaction.status` → `TransactionStatus` enum: `PENDING`, `COMPLETED`, `FAILED`, `CANCELLED`
- `User` is mapped to table `users` to avoid the reserved SQL keyword conflict.

## Database Configuration

`application.yaml` only contains the app name. You must add datasource config before running:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/payzen
    username: your_user
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```
