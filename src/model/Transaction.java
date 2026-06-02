package model;

import java.sql.Timestamp;
public class Transaction {
    private int       txnId;
    private String    fromAccount;
    private String    toAccount;
    private String    txnType;      // DEPOSIT, WITHDRAWAL, TRANSFER
    private double    amount;
    private double    balanceAfter;
    private String    description;
    private Timestamp txnDate;

    public Transaction() {}
    public Transaction(String fromAccount, String toAccount, String txnType,
                       double amount, double balanceAfter, String description) {
        this.fromAccount  = fromAccount;
        this.toAccount    = toAccount;
        this.txnType      = txnType;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.description  = description;
    }

    public int       getTxnId()        { return txnId; }
    public String    getFromAccount()  { return fromAccount; }
    public String    getToAccount()    { return toAccount; }
    public String    getTxnType()      { return txnType; }
    public double    getAmount()       { return amount; }
    public double    getBalanceAfter() { return balanceAfter; }
    public String    getDescription()  { return description; }
    public Timestamp getTxnDate()      { return txnDate; }

    public void setTxnId(int id)          { this.txnId = id; }
    public void setTxnDate(Timestamp t)   { this.txnDate = t; }

    @Override
    public String toString() {
        String account = fromAccount != null ? fromAccount : toAccount;
        String sign    = "DEPOSIT".equals(txnType) ? "+" : "-";
        return String.format("%-12s | %-10s | %s₹%,.2f | Bal: ₹%,.2f | %s",
            txnDate, txnType, sign, amount, balanceAfter, description);
    }
}
