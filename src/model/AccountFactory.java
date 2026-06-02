package model;

/**
 * Factory Method pattern — creates the correct Account subclass
 * based on the type string from MySQL. Demonstrates POLYMORPHISM.
 */
public class AccountFactory {

    public static Account create(String accountNumber, int customerId,
                                 String typeName, double balance, String status) {
        return switch (typeName.toUpperCase()) {
            case "SAVINGS" -> new SavingsAccount(accountNumber, customerId, balance, status);
            case "CURRENT" -> new CurrentAccount(accountNumber, customerId, balance, status);
            default -> throw new IllegalArgumentException("Unknown account type: " + typeName);
        };
    }
}
