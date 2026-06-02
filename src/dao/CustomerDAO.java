package dao;

import model.*;import java.util.List;
public interface CustomerDAO {
    int          addCustomer(Customer customer);           // returns generated customer_id
    Customer     getCustomerById(int customerId);
    Customer     getCustomerByEmail(String email);
    List<Customer> getAllCustomers();
}
