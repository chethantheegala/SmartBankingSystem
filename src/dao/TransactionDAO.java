package dao;

import model.*;import java.util.List;
public interface TransactionDAO {
    int            recordTransaction(Transaction txn);
    List<Transaction> getTransactionHistory(String accountNumber, int limit);
    List<Transaction> getAllTransactions();
}
