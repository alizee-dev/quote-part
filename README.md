# Quote-part

REST API for sharing expenses between two people with a fixed split, supporting documents, a dispute window and reimbursement tracking.

> 🚧 Work in progress.

## The problem

When two people share costs, for example two co-parents covering their children's extraordinary expenses, they have to keep every receipt, enter everything in a spreadsheet, work out each person's share and track what has been paid back. It is slow, error-prone and a source of disagreement.

Quote-part keeps expenses and their supporting documents in one place, calculates shares and the balance automatically, and keeps a reliable history of every action. The statements it produces are meant to be usable as evidence.

## Features

- **Expenses**: add an expense with one or more supporting documents (invoice, health insurance statement…). The same document can support several expenses.
- **Fixed split**: one percentage per group member, applied automatically.
- **Quarterly statement**: a frozen statement for each quarter, showing the previous balance, the period total and the amount due.
- **Disputes**: the other member can dispute a statement line, with a reason, within 15 days. The author can accept the dispute or reject it, in which case the amount is shown as "disputed".
- **Reimbursements**: one member declares a transfer, and the payee confirms it with the amount actually received (partial payments supported).
- **Traceability**: SHA-256 hash of every file, soft delete, versioned corrections and an audit log timestamped by the server.

## Main business rules

| Rule | Detail |
| --- | --- |
| Split | The percentages of a group add up to 100% |
| Share calculation | `BigDecimal`, rounded to the cent; the second share is computed by subtraction so the total always matches |
| Deletion | Only the author can delete an expense, and only while it is not part of a sent statement |
| Disputes | Allowed within 15 days of the statement being sent, never by the expense's author |
| Reimbursements | Deducted from the balance only once the payee confirms |
| Audit | The log is read-only |

## Design

### Use case diagram

![Use case diagram](docs/use-case.svg)

### Class diagram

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
        checkSplit()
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

- Java 21, Spring Boot 3
- Spring Web, Spring Data JPA, Validation
- PostgreSQL
- Maven

## Running the project

Requirements: Java 21 and a PostgreSQL database.

1. Create a `quotepart` database.
2. Set the connection in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/quotepart
   spring.datasource.username=<username>
   spring.datasource.password=<password>
   spring.jpa.hibernate.ddl-auto=update
   ```
3. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```

## Roadmap

- [ ] Groups and members, with split validation
- [ ] Expenses and supporting documents (upload, SHA-256 hash, versions, soft delete)
- [ ] Share and balance calculation
- [ ] Quarterly statements and disputes
- [ ] Reimbursements, including partial ones
- [ ] Accounts and login with Spring Security
- [ ] Audit log
- [ ] Tests, Docker Compose, Flyway, Swagger documentation, continuous integration
- [ ] Extras: hexagonal architecture, PDF export, email delivery, automatic receipt reading

## Author

Alizée — [GitHub](https://github.com/alizee-dev) · [LinkedIn](https://www.linkedin.com/in/alzbo)
