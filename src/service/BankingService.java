package service;

import dao.*;
import db.DBConnection;
import model.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business Logic Layer.
 * Coordinates AccountDAO, CustomerDAO, TransactionDAO.
 * Handles JDBC transactions for atomic multi-step operations.
 */
public class BankingService {

    private final AccountDAO     accountDAO;
    private final CustomerDAO    customerDAO;
    private final TransactionDAO transactionDAO;

    public BankingService() {
        this.accountDAO     = new AccountDAOImpl();
        this.customerDAO    = new CustomerDAOImpl();
        this.transactionDAO = new TransactionDAOImpl();
    }

    // ── Customer ──────────────────────────────────────────────────────────────

    public int registerCustomer(String name, String email, String phone, String address) {
        Customer existing = customerDAO.getCustomerByEmail(email);
        if (existing != null) {
            System.out.println("  Customer already exists. ID: " + existing.getCustomerId());
            return existing.getCustomerId();
        }
        Customer c = new Customer(0, name, email, phone, address);
        int id = customerDAO.addCustomer(c);
        if (id > 0) System.out.println("  Customer registered. ID: " + id);
        return id;
    }

    public Customer getCustomer(int customerId)  { return customerDAO.getCustomerById(customerId); }
    public List<Customer> getAllCustomers()       { return customerDAO.getAllCustomers(); }

    // ── Account ───────────────────────────────────────────────────────────────

    public String createAccount(int customerId, String type, double initialDeposit) {
        String minMsg = type.equalsIgnoreCase("SAVINGS") ? "₹500" : "₹0";
        if (type.equalsIgnoreCase("SAVINGS") && initialDeposit < 500) {
            System.out.println("  Savings account requires minimum deposit of ₹500.");
            return null;
        }
        String accountNumber = accountDAO.createAccount(customerId, type, initialDeposit);
        if (accountNumber != null) {
            // Record opening deposit as a transaction
            Transaction txn = new Transaction(null, accountNumber, "DEPOSIT",
                initialDeposit, initialDeposit, "Account opening deposit");
            transactionDAO.recordTransaction(txn);
            System.out.println("  Account created: " + accountNumber);
        }
        return accountNumber;
    }

    public Account getAccount(String accountNumber)               { return accountDAO.getAccount(accountNumber); }
    public List<Account> getAccountsByCustomer(int customerId)    { return accountDAO.getAccountsByCustomer(customerId); }
    public List<Account> getAllAccounts()                          { return accountDAO.getAllAccounts(); }

    // ── Deposit ───────────────────────────────────────────────────────────────

    public boolean deposit(String accountNumber, double amount) {
        Account acc = accountDAO.getAccount(accountNumber);
        if (acc == null)      { System.out.println("  Account not found."); return false; }
        if (!acc.isActive())  { System.out.println("  Account is not active."); return false; }

        acc.deposit(amount);
        accountDAO.updateBalance(accountNumber, acc.getBalance());

        Transaction txn = new Transaction(null, accountNumber, "DEPOSIT",
            amount, acc.getBalance(), "Cash deposit");
        transactionDAO.recordTransaction(txn);

        System.out.printf("  ₹%.2f deposited. New balance: ₹%.2f%n", amount, acc.getBalance());
        return true;
    }

    // ── Withdrawal ────────────────────────────────────────────────────────────

    public boolean withdraw(String accountNumber, double amount) {
        Account acc = accountDAO.getAccount(accountNumber);
        if (acc == null)     { System.out.println("  Account not found."); return false; }
        if (!acc.isActive()) { System.out.println("  Account is not active."); return false; }

        try {
            acc.withdraw(amount);  // business rule enforced inside Account subclass
        } catch (IllegalStateException e) {
            System.out.println("  " + e.getMessage());
            return false;
        }

        accountDAO.updateBalance(accountNumber, acc.getBalance());
        Transaction txn = new Transaction(accountNumber, null, "WITHDRAWAL",
            amount, acc.getBalance(), "Cash withdrawal");
        transactionDAO.recordTransaction(txn);

        System.out.printf("  ₹%.2f withdrawn. New balance: ₹%.2f%n", amount, acc.getBalance());
        return true;
    }

    // ── Transfer (JDBC Transaction — atomic) ──────────────────────────────────

    public boolean transfer(String fromAccountNo, String toAccountNo, double amount) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);   // BEGIN

            Account from = accountDAO.getAccount(fromAccountNo);
            Account to   = accountDAO.getAccount(toAccountNo);

            if (from == null || to == null) {
                System.out.println("  One or both accounts not found.");
                conn.rollback(); return false;
            }
            if (!from.isActive() || !to.isActive()) {
                System.out.println("  One or both accounts are inactive.");
                conn.rollback(); return false;
            }

            from.withdraw(amount);   // throws if insufficient
            to.deposit(amount);

            accountDAO.updateBalance(fromAccountNo, from.getBalance());
            accountDAO.updateBalance(toAccountNo,   to.getBalance());

            String desc = String.format("Transfer to %s", toAccountNo);
            transactionDAO.recordTransaction(new Transaction(
                fromAccountNo, toAccountNo, "TRANSFER", amount, from.getBalance(), desc));

            conn.commit();           // COMMIT
            System.out.printf("  ₹%.2f transferred from %s → %s%n", amount, fromAccountNo, toAccountNo);
            System.out.printf("  %s new balance: ₹%.2f%n", fromAccountNo, from.getBalance());
            return true;

        } catch (IllegalStateException e) {
            System.out.println("  Transfer failed: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            return false;
        } catch (SQLException e) {
            System.err.println("  DB error during transfer: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ── Balance & History ─────────────────────────────────────────────────────

    public void printBalanceStatement(String accountNumber) {
        Account acc = accountDAO.getAccount(accountNumber);
        if (acc == null) { System.out.println("  Account not found."); return; }

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║         ACCOUNT BALANCE STATEMENT        ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.printf ("  ║  Account No : %-27s ║%n", acc.getAccountNumber());
        System.out.printf ("  ║  Type       : %-27s ║%n", acc.getAccountType());
        System.out.printf ("  ║  Status     : %-27s ║%n", acc.getStatus());
        System.out.printf ("  ║  Balance    : ₹%-26.2f ║%n", acc.getBalance());
        if (acc.getInterestRate() > 0)
            System.out.printf("  ║  Interest   : %.2f%% p.a. (Est: ₹%-12.2f) ║%n",
                acc.getInterestRate(), acc.calculateInterest());
        if (acc.getOverdraftLimit() > 0)
            System.out.printf("  ║  Overdraft  : ₹%-26.2f ║%n", acc.getOverdraftLimit());
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    public void printTransactionHistory(String accountNumber, int limit) {
        List<Transaction> txns = transactionDAO.getTransactionHistory(accountNumber, limit);
        System.out.printf("%n  ── Last %d Transactions for %s ───────────────────%n", limit, accountNumber);
        if (txns.isEmpty()) { System.out.println("  No transactions found."); return; }
        System.out.printf("  %-20s %-12s %-12s %-14s %s%n", "Date", "Type", "Amount", "Balance", "Description");
        System.out.println("  " + "─".repeat(75));
        txns.forEach(t -> System.out.println("  " + t));
    }

    // ── Account Management ────────────────────────────────────────────────────

    public boolean freezeAccount(String accountNumber) {
        boolean ok = accountDAO.updateStatus(accountNumber, "FROZEN");
        if (ok) System.out.println("  Account " + accountNumber + " frozen.");
        return ok;
    }

    public boolean closeAccount(String accountNumber) {
        Account acc = accountDAO.getAccount(accountNumber);
        if (acc != null && acc.getBalance() > 0) {
            System.out.printf("  Account has balance ₹%.2f. Please withdraw before closing.%n", acc.getBalance());
            return false;
        }
        boolean ok = accountDAO.updateStatus(accountNumber, "CLOSED");
        if (ok) System.out.println("  Account " + accountNumber + " closed.");
        return ok;
    }
}
