package model;

import java.sql.Timestamp;
public class Customer {
    private int       customerId;
    private String    fullName;
    private String    email;
    private String    phone;
    private String    address;
    private Timestamp createdAt;

    public Customer() {}
    public Customer(int customerId, String fullName, String email, String phone, String address) {
        this.customerId = customerId;
        this.fullName   = fullName;
        this.email      = email;
        this.phone      = phone;
        this.address    = address;
    }

    public int       getCustomerId() { return customerId; }
    public String    getFullName()   { return fullName; }
    public String    getEmail()      { return email; }
    public String    getPhone()      { return phone; }
    public String    getAddress()    { return address; }
    public Timestamp getCreatedAt()  { return createdAt; }

    public void setCustomerId(int id)        { this.customerId = id; }
    public void setFullName(String name)     { this.fullName = name; }
    public void setEmail(String email)       { this.email = email; }
    public void setPhone(String phone)       { this.phone = phone; }
    public void setAddress(String address)   { this.address = address; }
    public void setCreatedAt(Timestamp t)    { this.createdAt = t; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | %s | %s", customerId, fullName, email, phone);
    }
}
