# Quote-part

REST API for sharing expenses between two people with a fixed split, supporting documents, a dispute window and reimbursement tracking.

> 🚧 Work in progress — see [Current status](#current-status) for what is already implemented.

## The problem

When two people share costs, for example two co-parents covering their children's extraordinary expenses, they have to keep every receipt, enter everything in a spreadsheet, work out each person's share and track what has been paid back. It is slow, error-prone and a source of disagreement.

Quote-part keeps expenses and their supporting documents in one place, calculates shares and the balance automatically, and keeps a reliable history of every action. The statements it produces are meant to be usable as evidence.

## Current status

### Implemented

- **Accounts**: registration and login, passwords hashed with BCrypt, stateless authentication with JWT.
- **Groups and members**: create a group (its creator becomes the first member), add members by email with their percentage.
- **Expenses**: record an expense in a group (the logged-in user is the payer) and list a group's expenses, most recent first.
- **Balance**: for each member, what they paid, their share and their balance — who owes whom.
- **Hexagonal architecture** for the balance calculation (see [Architecture](#architecture)).
- **API documentation** with Swagger UI.

### Planned

- **Supporting documents**: one or more files per expense (invoice, health insurance statement…), with a SHA-256 hash. The same document can support several expenses.
- **Quarterly statement**: a frozen statement for each quarter, showing the previous balance, the period total and the amount due.
- **Disputes**: the other member can dispute a statement line, with a reason, within 15 days. The author can accept the dispute or reject it, in which case the amount is shown as "disputed".
- **Reimbursements**: one member declares a transfer, and the payee confirms it with the amount actually received (partial payments supported).
- **Traceability**: soft delete, versioned corrections and an audit log timestamped by the server.

## Business rules

### Implemented

| Rule | Detail |
| --- | --- |
| Group access | Only members of a group can see it, add members, record or list expenses, and compute its balance |
| Membership | A user cannot be added twice to the same group |
| Split | The total of the percentages can never exceed 100% |
| Expenses before the group is complete | Expenses can be recorded while the group is below 100% (e.g. before the other member is invited) |
| Balance | Computed only when the percentages add up to exactly 100% |
| Share calculation | `BigDecimal`; each share is `total × percentage ÷ 100`, rounded to the cent (half up) |
| Expense date | Today or in the past |

### Planned

| Rule | Detail |
| --- | --- |
| Rounding | The last share computed by subtraction, so the shares always add up exactly to the total |
| Deletion | Only the author can delete an expense, and only while it is not part of a sent statement |
| Disputes | Allowed within 15 days of the statement being sent, never by the expense's author |
| Reimbursements | Deducted from the balance only once the payee confirms |
| Audit | The log is read-only |

## Architecture

Most of the application follows a classic **layered architecture**
(controller → service → repository): creating groups, adding members
and recording expenses are simple CRUD operations.

Hexagonal architecture was not part of my training curriculum: I studied
it on my own, out of curiosity, and applied it where it brings real value.
The **balance calculation** — the core business rule of Quote-part —
was refactored into a **hexagonal architecture** (ports and adapters),
so that the calculation does not depend on Spring, JPA or the database.

### Before: layered

![Layered architecture](docs/layered-architecture.svg)

The calculation and the JPA code were mixed in the same service method:
testing the calculation required Spring and a database.

### After: hexagonal

![Hexagonal architecture](docs/hexagonal-architecture.svg)

| Part | Package | Role |
| --- | --- | --- |
| Domain | `balance.domain` | `BalanceCalculator` and its records — pure Java, no framework |
| Port in | `balance.port.in` | `ComputeBalanceUseCase` — what the application offers |
| Port out | `balance.port.out` | `LoadBalanceDataPort` — what the domain needs |
| Application | `balance.application` | `BalanceService` — orchestrates ports and domain |
| Adapter in | `controller` | `GroupController` — HTTP → use case, domain → DTO |
| Adapter out | `balance.adapter.out` | `BalanceJpaAdapter` — loads data with JPA and maps it to domain objects |

**Why only this part?** The hexagonal architecture is applied where there
is business logic worth protecting. Simple CRUD stays layered on purpose,
to avoid unnecessary complexity.

**Benefits**
- The calculation can be unit-tested without Spring or a database.
- The data source can change (another database, an external API) by
  writing a new adapter, without touching the calculation.

## Design

### Use case diagram

![Use case diagram](docs/use-case.svg)

### Class diagram

This diagram shows the **target model** for the full scope of the project.
The current code implements a subset of it: `User`, `ExpenseGroup`, `Member` and a simplified `Expense`.

```mermaid
classDiagram
    direction TB

    class User {
        Long id
        String name
        String email
        String passwordHash
    }
    class Member {
        Long id
        User user
        ExpenseGroup group
        BigDecimal percentage
        calculateShare(amount)
    }
    class ExpenseGroup {
        Long id
        String name
        Instant createdAt
        List~Member~ members
        getTotalPercentage()
    }
    class Expense {
        Long id
        Member author
        String label
        LocalDate receiptDate
        BigDecimal amount
        Category category
        List~SupportingDocument~ documents
        Expense previousVersion
        ExpenseStatus status
        Instant createdAt
        correct(member, data)
        delete(member)
    }
    class SupportingDocument {
        Long id
        String reference
        DocumentType type
        String fileName
        String mimeType
        String storagePath
        String sha256Hash
        Instant uploadedAt
        verifyHash()
    }
    class Statement {
        Long id
        ExpenseGroup group
        LocalDate periodStart
        LocalDate periodEnd
        Instant sentAt
        LocalDate disputeDeadline
        BigDecimal previousBalance
        BigDecimal periodTotal
        BigDecimal amountDue
        StatementStatus status
        isWithinDisputePeriod()
        close()
    }
    class StatementLine {
        Long id
        Statement statement
        Expense expense
        BigDecimal shareDue
        LineStatus status
        dispute(member, reason)
    }
    class Dispute {
        Long id
        StatementLine line
        Member author
        String reason
        Instant disputedAt
        String response
        Instant respondedAt
        DisputeStatus status
        accept(member)
        reject(member, response)
    }
    class Reimbursement {
        Long id
        Member payer
        Member payee
        Member declaredBy
        BigDecimal declaredAmount
        BigDecimal receivedAmount
        LocalDate transferDate
        Instant declaredAt
        SupportingDocument proof
        ReimbursementStatus status
        Instant respondedAt
        String refusalReason
        confirm(member, receivedAmount)
        refuse(member, reason)
    }
    class AuditEvent {
        Long id
        Instant timestamp
        User actor
        String action
        String entityType
        Long entityId
    }

    User "1" -- "*" Member
    Member "2" -- "1" ExpenseGroup
    Member "1" -- "*" Expense : author
    Expense "*" -- "*" SupportingDocument : documents
    ExpenseGroup "1" -- "*" Statement
    Statement "1" -- "*" StatementLine
    Expense "1" -- "0..1" StatementLine
    StatementLine "1" -- "0..1" Dispute
    Member "1" -- "*" Reimbursement : payer / payee
    Reimbursement "*" -- "0..1" SupportingDocument : proof
    User "1" -- "*" AuditEvent : actor
```

Enumerations:

| Enum | Values |
| --- | --- |
| `Category` | SCHOOL, HEALTH, ACTIVITIES, OTHER |
| `DocumentType` | INVOICE, HEALTH_INSURANCE_STATEMENT, PAYMENT_PROOF |
| `ExpenseStatus` | ACTIVE, CORRECTED, DELETED |
| `StatementStatus` | DRAFT, SENT, CLOSED |
| `LineStatus` | PENDING, ACCEPTED, DISPUTED, WITHDRAWN |
| `DisputeStatus` | OPEN, ACCEPTED, REJECTED |
| `ReimbursementStatus` | PENDING, CONFIRMED, REFUSED |

## Tech stack

- Java 21, Spring Boot 4
- Spring Web, Spring Data JPA, Validation
- Spring Security, JWT (jjwt), BCrypt
- PostgreSQL
- springdoc-openapi (Swagger UI)
- JUnit 5, AssertJ
- Maven

## Running the project

Requirements: Java 21 and a PostgreSQL database.

1. Create a `quotepart` database.
2. Set the connection and the JWT secret in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/quotepart
   spring.datasource.username=<username>
   spring.datasource.password=<password>
   spring.jpa.hibernate.ddl-auto=update

   jwt.secret=<base64-encoded secret, at least 256 bits>
   ```
3. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open Swagger UI: <http://localhost:8080/swagger-ui/index.html>

## Using the API

1. **Register** with `POST /auth/register`, then **log in** with `POST /auth/login` to get a JWT.
2. In Swagger UI, click **Authorize** and paste the token.
3. All other endpoints require this token.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/auth/register` | Create an account |
| POST | `/auth/login` | Log in and get a JWT |
| GET | `/users/me` | Profile of the logged-in user |
| POST | `/groups` | Create a group (you become its first member) |
| POST | `/groups/{groupId}/members` | Add a member by email, with a percentage |
| GET | `/groups/{groupId}` | Get a group with its members |
| POST | `/groups/{groupId}/expenses` | Record an expense (you are the payer) |
| GET | `/groups/{groupId}/expenses` | List the group's expenses, most recent first |
| GET | `/groups/{groupId}/balance` | Compute the balance: who owes whom |

## Roadmap

- [x] Accounts and login with Spring Security and JWT
- [x] Groups and members, with split validation
- [x] Expenses (create, list)
- [x] Share and balance calculation
- [x] Swagger documentation
- [x] Hexagonal architecture for the balance calculation
- [ ] Unit tests for the balance calculation
- [ ] Supporting documents (upload, SHA-256 hash)
- [ ] Expense versions and soft delete
- [ ] Quarterly statements and disputes
- [ ] Reimbursements, including partial ones
- [ ] Audit log
- [ ] Docker Compose, Flyway, continuous integration
- [ ] Extras: PDF export, email delivery, automatic receipt reading

## Author

Alizée — [GitHub](https://github.com/alizee-dev) · [LinkedIn](https://www.linkedin.com/in/alzbo)