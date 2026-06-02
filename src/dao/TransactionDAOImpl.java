package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public int recordTransaction(Transaction txn) {
        String sql = """
            INSERT INTO transactions
                (from_account, to_account, txn_type, amount, balance_after, description)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, txn.getFromAccount());
            ps.setString(2, txn.getToAccount());
            ps.setString(3, txn.getTxnType());
            ps.setDouble(4, txn.getAmount());
            ps.setDouble(5, txn.getBalanceAfter());
            ps.setString(6, txn.getDescription());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] recordTransaction error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public List<Transaction> getTransactionHistory(String accountNumber, int limit) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT * FROM transactions
            WHERE from_account = ? OR to_account = ?
            ORDER BY txn_date DESC
            LIMIT ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, accountNumber);
            ps.setInt(3, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapTransaction(rs));
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] getHistory error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY txn_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapTransaction(rs));
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] getAllTransactions error: " + e.getMessage());
        }
        return list;
    }

    private Transaction mapTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction(
            rs.getString("from_account"), rs.getString("to_account"),
            rs.getString("txn_type"),     rs.getDouble("amount"),
            rs.getDouble("balance_after"), rs.getString("description")
        );
        t.setTxnId(rs.getInt("txn_id"));
        t.setTxnDate(rs.getTimestamp("txn_date"));
        return t;
    }
}
