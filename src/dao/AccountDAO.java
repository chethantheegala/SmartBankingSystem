package dao;

import model.*;import java.util.List;
public interface AccountDAO {
    String  createAccount(int customerId, String type, double initialDeposit); // returns account number
    Account getAccount(String accountNumber);
    List<Account> getAccountsByCustomer(int customerId);
    boolean updateBalance(String accountNumber, double newBalance);
    boolean updateStatus(String accountNumber, String status);
    List<Account> getAllAccounts();
}
