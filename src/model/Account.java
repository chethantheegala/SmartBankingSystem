package model;

import java.sql.Timestamp;

// ════════════════════════════════════════════════════════════════════
// Abstract Base Class — demonstrates ABSTRACTION & ENCAPSULATION
// ════════════════════════════════════════════════════════════════════
public abstract class Account {

    // Private fields — ENCAPSULATION
    private String    accountNumber;
    private int       customerId;
    private int       typeId;
    private double    balance;
    private String    status;
    private Timestamp openedAt;

    public Account(String accountNumber, int customerId, int typeId, double balance, String status) {
        this.accountNumber = accountNumber;
        this.customerId    = customerId;
        this.typeId        = typeId;
        this.balance       = balance;
        this.status        = status;
    }

    // ── Abstract methods — subclasses MUST implement (ABSTRACTION) ──
    public abstract String getAccountType();
    public abstract double getInterestRate();
    public abstract double getOverdraftLimit();
    public abstract double getMinimumBalance();
    public abstract double calculateInterest();   // POLYMORPHISM hook

    // ── Concrete shared logic ────────────────────────────────────────
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        this.balance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        double effectiveBalance = this.balance + getOverdraftLimit();
        if (amount > effectiveBalance)
            throw new IllegalStateException("Insufficient funds. Available: ₹" + String.format("%.2f", effectiveBalance));
        if ((this.balance - amount) < getMinimumBalance() && getMinimumBalance() > 0)
            throw new IllegalStateException("Cannot go below minimum balance of ₹" + getMinimumBalance());
        this.balance -= amount;
    }

    // ── Getters & Setters ────────────────────────────────────────────
    public String    getAccountNumber() { return accountNumber; }
    public int       getCustomerId()    { return customerId; }
    public int       getTypeId()        { return typeId; }
    public double    getBalance()       { return balance; }
    public String    getStatus()        { return status; }
    public Timestamp getOpenedAt()      { return openedAt; }

    public void setBalance(double balance)  { this.balance = balance; }
    public void setStatus(String status)    { this.status  = status; }
    public void setOpenedAt(Timestamp t)    { this.openedAt = t; }

    public boolean isActive() { return "ACTIVE".equals(status); }

    @Override
    public String toString() {
        return String.format("Account: %-10s | Type: %-8s | Balance: ₹%,.2f | Status: %s",
            accountNumber, getAccountType(), balance, status);
    }
}


// ════════════════════════════════════════════════════════════════════
// SavingsAccount — INHERITANCE + POLYMORPHISM
// ════════════════════════════════════════════════════════════════════
class SavingsAccount extends Account {

    private static final double INTEREST_RATE   = 4.00;
    private static final double OVERDRAFT_LIMIT = 0.00;
    private static final double MIN_BALANCE     = 500.00;
    private static final int    MAX_WITHDRAWALS_PER_MONTH = 6;

    public SavingsAccount(String accountNumber, int customerId, double balance, String status) {
        super(accountNumber, customerId, 1, balance, status);
    }

    @Override public String getAccountType()    { return "SAVINGS"; }
    @Override public double getInterestRate()   { return INTEREST_RATE; }
    @Override public double getOverdraftLimit() { return OVERDRAFT_LIMIT; }
    @Override public double getMinimumBalance() { return MIN_BALANCE; }

    /** Annual interest earned on current balance */
    @Override
    public double calculateInterest() {
        return getBalance() * (INTEREST_RATE / 100);
    }

    public int getMaxWithdrawalsPerMonth() { return MAX_WITHDRAWALS_PER_MONTH; }
}


// ════════════════════════════════════════════════════════════════════
// CurrentAccount — INHERITANCE + POLYMORPHISM
// ════════════════════════════════════════════════════════════════════
class CurrentAccount extends Account {

    private static final double INTEREST_RATE   = 0.00;
    private static final double OVERDRAFT_LIMIT = 10000.00;
    private static final double MIN_BALANCE     = 0.00;

    public CurrentAccount(String accountNumber, int customerId, double balance, String status) {
        super(accountNumber, customerId, 2, balance, status);
    }

    @Override public String getAccountType()    { return "CURRENT"; }
    @Override public double getInterestRate()   { return INTEREST_RATE; }
    @Override public double getOverdraftLimit() { return OVERDRAFT_LIMIT; }
    @Override public double getMinimumBalance() { return MIN_BALANCE; }

    /** Current accounts earn no interest */
    @Override
    public double calculateInterest() { return 0.00; }

    public double getAvailableOverdraft() { return OVERDRAFT_LIMIT; }
}
