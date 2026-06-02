package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class AccountDAOImpl implements AccountDAO {

    /** Generates account number: SAV-XXXX or CUR-XXXX */
    private String generateAccountNumber(String type) throws SQLException {
        String prefix = type.equalsIgnoreCase("SAVINGS") ? "SAV" : "CUR";
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number LIKE ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, prefix + "-%");
            ResultSet rs = ps.executeQuery();
            int count = rs.next() ? rs.getInt(1) : 0;
            return String.format("%s-%04d", prefix, count + 1);
        }
    }

    @Override
    public String createAccount(int customerId, String type, double initialDeposit) {
        String sql = """
            INSERT INTO accounts (account_number, customer_id, type_id, balance, status)
            VALUES (?, ?, (SELECT type_id FROM account_types WHERE type_name = ?), ?, 'ACTIVE')
            """;
        try {
            String accountNumber = generateAccountNumber(type);
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
                ps.setString(1, accountNumber);
                ps.setInt(2, customerId);
                ps.setString(3, type.toUpperCase());
                ps.setDouble(4, initialDeposit);
                ps.executeUpdate();
                return accountNumber;
            }
        } catch (SQLException e) {
            System.err.println("[AccountDAO] createAccount error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Account getAccount(String accountNumber) {
        String sql = """
            SELECT a.account_number, a.customer_id, at.type_name, a.balance, a.status, a.opened_at
            FROM accounts a JOIN account_types at ON a.type_id = at.type_id
            WHERE a.account_number = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapAccount(rs);
        } catch (SQLException e) {
            System.err.println("[AccountDAO] getAccount error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Account> getAccountsByCustomer(int customerId) {
        List<Account> list = new ArrayList<>();
        String sql = """
            SELECT a.account_number, a.customer_id, at.type_name, a.balance, a.status, a.opened_at
            FROM accounts a JOIN account_types at ON a.type_id = at.type_id
            WHERE a.customer_id = ?
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) {
            System.err.println("[AccountDAO] getByCustomer error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean updateBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AccountDAO] updateBalance error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateStatus(String accountNumber, String status) {
        String sql = "UPDATE accounts SET status = ? WHERE account_number = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AccountDAO] updateStatus error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>();
        String sql = """
            SELECT a.account_number, a.customer_id, at.type_name, a.balance, a.status, a.opened_at
            FROM accounts a JOIN account_types at ON a.type_id = at.type_id
            ORDER BY a.opened_at DESC
            """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapAccount(rs));
        } catch (SQLException e) {
            System.err.println("[AccountDAO] getAllAccounts error: " + e.getMessage());
        }
        return list;
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        Account acc = AccountFactory.create(
            rs.getString("account_number"),
            rs.getInt("customer_id"),
            rs.getString("type_name"),
            rs.getDouble("balance"),
            rs.getString("status")
        );
        acc.setOpenedAt(rs.getTimestamp("opened_at"));
        return acc;
    }
}
