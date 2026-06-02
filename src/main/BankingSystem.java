package main;

import db.DBConnection;
import model.*;
import service.BankingService;
import util.ConsoleHelper;
import java.util.List;

/**
 * Entry point — Smart Banking System console application.
 * Run: java -cp .:mysql-connector-java.jar main.BankingSystem
 */
public class BankingSystem {

    private static final BankingService bank = new BankingService();

    public static void main(String[] args) {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║         SMART BANKING SYSTEM SIMULATION          ║");
        System.out.println("  ║         Core Java · JDBC · MySQL · OOP           ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            ConsoleHelper.printHeader("Main Menu");
            System.out.println("  ── Customer ───────────────────────────────────");
            System.out.println("   1. Register Customer");
            System.out.println("   2. View All Customers");
            System.out.println("  ── Account ────────────────────────────────────");
            System.out.println("   3. Create Account (Savings / Current)");
            System.out.println("   4. View Account Details");
            System.out.println("   5. View All Accounts");
            System.out.println("  ── Transactions ───────────────────────────────");
            System.out.println("   6. Deposit");
            System.out.println("   7. Withdraw");
            System.out.println("   8. Transfer Funds");
            System.out.println("   9. Balance Inquiry");
            System.out.println("  10. Transaction History");
            System.out.println("  ── Management ─────────────────────────────────");
            System.out.println("  11. Freeze Account");
            System.out.println("  12. Close Account");
            System.out.println("   0. Exit");
            ConsoleHelper.printDivider();

            int choice = ConsoleHelper.readInt("  Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1  -> registerCustomer();
                case 2  -> viewAllCustomers();
                case 3  -> createAccount();
                case 4  -> viewAccount();
                case 5  -> viewAllAccounts();
                case 6  -> deposit();
                case 7  -> withdraw();
                case 8  -> transfer();
                case 9  -> balanceInquiry();
                case 10 -> transactionHistory();
                case 11 -> freezeAccount();
                case 12 -> closeAccount();
                case 0  -> running = false;
                default -> ConsoleHelper.error("Invalid choice. Try again.");
            }
        }
        DBConnection.closeConnection();
        System.out.println("\n  Thank you for using Smart Banking System. Goodbye!\n");
    }

    // ── 1. Register Customer ──────────────────────────────────────────────────
    private static void registerCustomer() {
        ConsoleHelper.printHeader("Register New Customer");
        String name    = ConsoleHelper.readString("  Full Name : ");
        String email   = ConsoleHelper.readString("  Email     : ");
        String phone   = ConsoleHelper.readString("  Phone     : ");
        String address = ConsoleHelper.readString("  Address   : ");

        int id = bank.registerCustomer(name, email, phone, address);
        if (id > 0) ConsoleHelper.success("Customer registered. ID: " + id);
        else        ConsoleHelper.error("Registration failed.");
        ConsoleHelper.pressEnter();
    }

    // ── 2. View All Customers ─────────────────────────────────────────────────
    private static void viewAllCustomers() {
        ConsoleHelper.printHeader("All Customers");
        List<Customer> list = bank.getAllCustomers();
        if (list.isEmpty()) { ConsoleHelper.info("No customers found."); }
        else {
            System.out.printf("  %-6s %-22s %-28s %s%n", "ID", "Name", "Email", "Phone");
            ConsoleHelper.printDivider();
            list.forEach(c -> System.out.printf("  %-6d %-22s %-28s %s%n",
                c.getCustomerId(), c.getFullName(), c.getEmail(), c.getPhone()));
        }
        ConsoleHelper.pressEnter();
    }

    // ── 3. Create Account ─────────────────────────────────────────────────────
    private static void createAccount() {
        ConsoleHelper.printHeader("Create New Account");
        int    customerId = ConsoleHelper.readInt("  Customer ID        : ");
        System.out.println("  Account type: 1. SAVINGS (4% interest, min ₹500)");
        System.out.println("                2. CURRENT (overdraft ₹10,000)");
        int    typeChoice = ConsoleHelper.readInt("  Choose type (1/2)  : ");
        String type       = (typeChoice == 1) ? "SAVINGS" : "CURRENT";
        double deposit    = ConsoleHelper.readDouble("  Initial Deposit ₹  : ");

        String accNum = bank.createAccount(customerId, type, deposit);
        if (accNum != null) ConsoleHelper.success("Account created: " + accNum);
        else                ConsoleHelper.error("Account creation failed.");
        ConsoleHelper.pressEnter();
    }

    // ── 4. View Account ───────────────────────────────────────────────────────
    private static void viewAccount() {
        ConsoleHelper.printHeader("Account Details");
        String accNum = ConsoleHelper.readString("  Account Number: ");
        Account acc   = bank.getAccount(accNum);
        if (acc == null) { ConsoleHelper.error("Account not found."); }
        else {
            System.out.println();
            System.out.println("  " + acc);
            System.out.printf ("  Interest Rate  : %.2f%% p.a.%n", acc.getInterestRate());
            System.out.printf ("  Overdraft Limit: ₹%.2f%n",        acc.getOverdraftLimit());
            System.out.printf ("  Min Balance    : ₹%.2f%n",        acc.getMinimumBalance());
            System.out.printf ("  Est. Interest  : ₹%.2f / year%n", acc.calculateInterest());
            System.out.printf ("  Opened On      : %s%n",           acc.getOpenedAt());
        }
        ConsoleHelper.pressEnter();
    }

    // ── 5. View All Accounts ──────────────────────────────────────────────────
    private static void viewAllAccounts() {
        ConsoleHelper.printHeader("All Accounts");
        List<Account> list = bank.getAllAccounts();
        if (list.isEmpty()) { ConsoleHelper.info("No accounts found."); }
        else {
            System.out.printf("  %-12s %-10s %-15s %s%n", "Account", "Type", "Balance", "Status");
            ConsoleHelper.printDivider();
            list.forEach(a -> System.out.printf(" %-12s %-10s %.2f %s%n",
                    a.getAccountNumber(), a.getAccountType(), a.getBalance(), a.getStatus()));
        }
        ConsoleHelper.pressEnter();
    }

    // ── 6. Deposit ────────────────────────────────────────────────────────────
    private static void deposit() {
        ConsoleHelper.printHeader("Deposit Funds");
        String accNum = ConsoleHelper.readString("  Account Number : ");
        double amount = ConsoleHelper.readDouble("  Amount ₹       : ");
        bank.deposit(accNum, amount);
        ConsoleHelper.pressEnter();
    }

    // ── 7. Withdraw ───────────────────────────────────────────────────────────
    private static void withdraw() {
        ConsoleHelper.printHeader("Withdraw Funds");
        String accNum = ConsoleHelper.readString("  Account Number : ");
        double amount = ConsoleHelper.readDouble("  Amount ₹       : ");
        bank.withdraw(accNum, amount);
        ConsoleHelper.pressEnter();
    }

    // ── 8. Transfer ───────────────────────────────────────────────────────────
    private static void transfer() {
        ConsoleHelper.printHeader("Transfer Funds");
        String from   = ConsoleHelper.readString("  From Account : ");
        String to     = ConsoleHelper.readString("  To Account   : ");
        double amount = ConsoleHelper.readDouble("  Amount ₹     : ");

        String confirm = ConsoleHelper.readString(
            String.format("  Transfer ₹%.2f from %s → %s? (y/n): ", amount, from, to));
        if (confirm.equalsIgnoreCase("y")) bank.transfer(from, to, amount);
        else ConsoleHelper.info("Transfer cancelled.");
        ConsoleHelper.pressEnter();
    }

    // ── 9. Balance Inquiry ────────────────────────────────────────────────────
    private static void balanceInquiry() {
        ConsoleHelper.printHeader("Balance Inquiry");
        String accNum = ConsoleHelper.readString("  Account Number: ");
        bank.printBalanceStatement(accNum);
        ConsoleHelper.pressEnter();
    }

    // ── 10. Transaction History ───────────────────────────────────────────────
    private static void transactionHistory() {
        ConsoleHelper.printHeader("Transaction History");
        String accNum = ConsoleHelper.readString("  Account Number     : ");
        int    limit  = ConsoleHelper.readInt("  Records to show    : ");
        bank.printTransactionHistory(accNum, limit);
        ConsoleHelper.pressEnter();
    }

    // ── 11. Freeze Account ────────────────────────────────────────────────────
    private static void freezeAccount() {
        ConsoleHelper.printHeader("Freeze Account");
        String accNum = ConsoleHelper.readString("  Account Number: ");
        bank.freezeAccount(accNum);
        ConsoleHelper.pressEnter();
    }

    // ── 12. Close Account ─────────────────────────────────────────────────────
    private static void closeAccount() {
        ConsoleHelper.printHeader("Close Account");
        String accNum  = ConsoleHelper.readString("  Account Number: ");
        String confirm = ConsoleHelper.readString("  Are you sure? (y/n): ");
        if (confirm.equalsIgnoreCase("y")) bank.closeAccount(accNum);
        else ConsoleHelper.info("Cancelled.");
        ConsoleHelper.pressEnter();
    }
}
