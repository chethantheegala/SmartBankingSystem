# 🏦 Smart Banking System Simulation

> Console-based banking system built with **Core Java · JDBC · MySQL · OOP Principles**

---

## 📁 Project Structure

```
SmartBankingSystem/
├── db/
│   └── schema.sql                      ← Run this first in MySQL
└── src/
    ├── db/
    │   └── DBConnection.java           ← Singleton JDBC connection manager
    ├── model/
    │   ├── Account.java                ← Abstract base class (+ SavingsAccount, CurrentAccount)
    │   ├── AccountFactory.java         ← Factory method — maps DB type to subclass
    │   └── Customer.java / Transaction.java
    ├── dao/
    │   ├── AccountDAO.java / CustomerDAO.java / TransactionDAO.java
    │   └── AccountDAOImpl.java / CustomerDAOImpl.java / TransactionDAOImpl.java
    ├── service/
    │   └── BankingService.java         ← Business logic + JDBC transaction management
    ├── util/
    │   └── ConsoleHelper.java          ← Input/output utilities
    └── main/
        └── BankingSystem.java          ← Entry point, 12-option console menu
```

---

## 🧱 OOP Principles Applied

| Principle | Implementation |
|---|---|
| **Encapsulation** | All fields in `Account`, `Customer`, `Transaction` are `private` with validated getters/setters |
| **Abstraction** | `Account` is `abstract` — cannot instantiate directly. Forces `getAccountType()`, `calculateInterest()`, `getOverdraftLimit()` in every subclass |
| **Inheritance** | `SavingsAccount` and `CurrentAccount` both extend `Account`, inheriting `deposit()`, `withdraw()`, `toString()` |
| **Polymorphism** | `calculateInterest()` returns 4% on balance for Savings, `0` for Current. `withdraw()` enforces different rules per type. `AccountFactory.create()` returns correct subclass at runtime |

---

## 🗄️ Database Schema

| Table | Purpose |
|---|---|
| `account_types` | Savings vs Current config (interest rate, overdraft, min balance) |
| `customers` | Customer profiles |
| `accounts` | Individual accounts with real-time balance |
| `transactions` | Full audit trail — DEPOSIT, WITHDRAWAL, TRANSFER |

---

## 🔒 Key JDBC Patterns

| Pattern | Where Used |
|---|---|
| `PreparedStatement` | Every query — prevents SQL injection |
| `RETURN_GENERATED_KEYS` | Get auto-increment IDs after INSERT |
| `setAutoCommit(false)` + `commit()` / `rollback()` | `transfer()` — atomic debit + credit |
| Singleton `DBConnection` | One shared connection across all DAOs |

---

## ⚙️ Setup & Run

### Prerequisites
- JDK 11+
- MySQL 8.0+
- `mysql-connector-java-8.x.x.jar`

### Steps

```bash
# 1. Create the database
mysql -u root -p < db/schema.sql

# 2. Set your password in DBConnection.java
#    private static final String PASSWORD = "your_password";

# 3. Compile
javac -cp .:mysql-connector-java.jar src/**/*.java -d out/

# 4. Run
java -cp out:mysql-connector-java.jar main.BankingSystem
```

---

## 🖥️ Console Session Example

```
  ╔══════════════════════════════════════════════════╗
  ║         SMART BANKING SYSTEM SIMULATION          ║
  ║         Core Java · JDBC · MySQL · OOP           ║
  ╚══════════════════════════════════════════════════╝

  Enter choice: 8   ← Transfer Funds

  From Account : SAV-0001
  To Account   : SAV-0002
  Amount ₹     : 5000
  Transfer ₹5000.00 from SAV-0001 → SAV-0002? (y/n): y

  ✓ ₹5000.00 transferred from SAV-0001 → SAV-0002
  ✓ SAV-0001 new balance: ₹45,000.00

  Enter choice: 9   ← Balance Inquiry

  ╔══════════════════════════════════════════════╗
  ║         ACCOUNT BALANCE STATEMENT            ║
  ╠══════════════════════════════════════════════╣
  ║  Account No : SAV-0001                       ║
  ║  Type       : SAVINGS                        ║
  ║  Status     : ACTIVE                         ║
  ║  Balance    : ₹45,000.00                     ║
  ║  Interest   : 4.00% p.a. (Est: ₹1,800.00)   ║
  ╚══════════════════════════════════════════════╝
```

---

## 🚀 Future Enhancements

- [ ] Custom exceptions (`InsufficientFundsException`, `AccountNotFoundException`)
- [ ] Password-protected customer login
- [ ] Monthly interest credit scheduler (Java Timer)
- [ ] Connection pooling with HikariCP
- [ ] Export statement as PDF / CSV
- [ ] JavaFX GUI layer

---

*Built with Core Java · JDBC · MySQL · OOP — no external frameworks.*
