# Error Log

A running record of bugs found in this project — root cause, fix, and lesson learned.

---

## #001 — 500 on `GET /api/users/{id}`

**Date:** 2026-05-04

### Symptom
```json
{
  "status": 500,
  "message": "An unexpected error occurred",
  "timestamp": "2026-05-04T11:48:46.4274317"
}
```

### Root Cause
`@Data` from Lombok was used on JPA entities that have bidirectional relationships:

- `User` has `@OneToOne(mappedBy = "user") Wallet wallet`
- `Wallet` has `@OneToOne User user` + `@OneToMany List<Transaction> transactions`
- `Transaction` has `@ManyToOne Wallet wallet`

`@Data` auto-generates `hashCode()`, `equals()`, and `toString()` using **all fields**, including relationship fields. This creates infinite recursion:

```
User.hashCode()
  → wallet.hashCode()
    → user.hashCode()
      → wallet.hashCode()
        → ... StackOverflowError
```

Hibernate triggers `hashCode()` internally for entity identity management, which is what caused the crash on every fetch.

The `GlobalExceptionHandler` made it worse by catching `Exception` silently — no logging, so the real exception was invisible.

### Fix

**Entities** — excluded relationship fields from `equals`/`hashCode`/`toString`:

```java
// User.java
@ToString(exclude = "wallet")
@EqualsAndHashCode(exclude = "wallet")

// Wallet.java
@ToString(exclude = {"user", "transactions"})
@EqualsAndHashCode(exclude = {"user", "transactions"})

// Transaction.java
@ToString(exclude = "wallet")
@EqualsAndHashCode(exclude = "wallet")
```

**GlobalExceptionHandler** — added logging so the real exception is always visible in the console:

```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
    log.error("Unexpected error", ex);   // <-- added
    
}
```

Also added a dedicated handler for `MethodArgumentTypeMismatchException` (e.g. passing an invalid UUID as a path variable) so it returns `400` instead of `500`.

### Lesson
> Never use `@Data` on JPA entities that have bidirectional relationships without explicitly excluding the relationship fields from `equals`/`hashCode`/`toString`. Lombok does not know about JPA — it will happily generate circular calls.
>
> Always log the real exception in your generic handler. A silent 500 is the hardest bug to debug.

---

## #002 — Sensitive credentials exposed in `application.yaml`

**Date:** 2026-05-04

### Symptom
Database URL, username, and password were hardcoded in plain text in `application.yaml` and visible to anyone with access to the source code or git history.

```yaml
datasource:
  url: jdbc:postgresql://...neon.tech/neondb?sslmode=require
  username: neondb_owner
  password: npg_vf6w5rYGTQAC   # ← exposed
```

### Root Cause
Credentials written directly into a config file that is committed to version control.

### Fix
Replaced hardcoded values with environment variable placeholders:

```yaml
datasource:
  url: ${DB_URL}
  username: ${DB_USERNAME}
  password: ${DB_PASSWORD}
```

Added `.env` to `.gitignore`. Created `.env.example` as a safe template to commit.

### Lesson
> Config files are committed to git. Secrets must live in environment variables or a secrets manager — never in source code. If a secret is ever committed, treat it as compromised and rotate it immediately, even if you delete it afterward (git history remembers).
