package dao;

import db.DBConnection;import model.*;import java.sql.*;import java.util.ArrayList;import java.util.List;
public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public int addCustomer(Customer c) {
        String sql = "INSERT INTO customers (full_name, email, phone, address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getAddress());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            System.err.println("[CustomerDAO] addCustomer error: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public Customer getCustomerById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCustomer(rs);
        } catch (SQLException e) {
            System.err.println("[CustomerDAO] getById error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Customer getCustomerByEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCustomer(rs);
        } catch (SQLException e) {
            System.err.println("[CustomerDAO] getByEmail error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY full_name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapCustomer(rs));
        } catch (SQLException e) {
            System.err.println("[CustomerDAO] getAllCustomers error: " + e.getMessage());
        }
        return list;
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        Customer c = new Customer(
            rs.getInt("customer_id"), rs.getString("full_name"),
            rs.getString("email"),   rs.getString("phone"),
            rs.getString("address")
        );
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}
