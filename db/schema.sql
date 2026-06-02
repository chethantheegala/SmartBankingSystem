-- ============================================================
--  Smart Banking System — MySQL Schema
--  Run: mysql -u root -p < db/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

-- ------------------------------------------------------------
-- 1. Account Types (lookup table)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS account_types (
    type_id     INT AUTO_INCREMENT PRIMARY KEY,
    type_name   VARCHAR(20) NOT NULL UNIQUE,   -- SAVINGS, CURRENT
    interest_rate   DECIMAL(5,2) DEFAULT 0.00,
    overdraft_limit DECIMAL(15,2) DEFAULT 0.00,
    min_balance     DECIMAL(15,2) DEFAULT 0.00
);

-- ------------------------------------------------------------
-- 2. Customers
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id  INT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    phone        VARCHAR(15)  NOT NULL,
    address      VARCHAR(255),
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- 3. Accounts
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS accounts (
    account_number  VARCHAR(20)   PRIMARY KEY,
    customer_id     INT           NOT NULL,
    type_id         INT           NOT NULL,
    balance         DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status          ENUM('ACTIVE','FROZEN','CLOSED') DEFAULT 'ACTIVE',
    opened_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (type_id)     REFERENCES account_types(type_id),
    CHECK (balance >= 0)
);

-- ------------------------------------------------------------
-- 4. Transactions
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS transactions (
    txn_id          INT AUTO_INCREMENT PRIMARY KEY,
    from_account    VARCHAR(20),
    to_account      VARCHAR(20),
    txn_type        ENUM('DEPOSIT','WITHDRAWAL','TRANSFER') NOT NULL,
    amount          DECIMAL(15,2) NOT NULL,
    balance_after   DECIMAL(15,2),
    description     VARCHAR(255),
    txn_date        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account) REFERENCES accounts(account_number),
    FOREIGN KEY (to_account)   REFERENCES accounts(account_number),
    CHECK (amount > 0)
);

-- ------------------------------------------------------------
-- Indexes
-- ------------------------------------------------------------
CREATE INDEX idx_txn_from    ON transactions(from_account);
CREATE INDEX idx_txn_to      ON transactions(to_account);
CREATE INDEX idx_txn_date    ON transactions(txn_date);
CREATE INDEX idx_acc_customer ON accounts(customer_id);

-- ------------------------------------------------------------
-- Seed Data
-- ------------------------------------------------------------
INSERT INTO account_types (type_name, interest_rate, overdraft_limit, min_balance) VALUES
  ('SAVINGS', 4.00,     0.00,  500.00),
  ('CURRENT', 0.00, 10000.00,    0.00);

INSERT INTO customers (full_name, email, phone, address) VALUES
  ('Arjun Sharma',  'arjun@example.com',  '9876543210', 'Hyderabad, TS'),
  ('Priya Reddy',   'priya@example.com',  '9123456780', 'Bangalore, KA'),
  ('Vikram Nair',   'vikram@example.com', '9988776655', 'Chennai, TN');

INSERT INTO accounts (account_number, customer_id, type_id, balance, status) VALUES
  ('SAV-0001', 1, 1, 50000.00, 'ACTIVE'),
  ('SAV-0002', 2, 1, 30000.00, 'ACTIVE'),
  ('CUR-0001', 3, 2, 75000.00, 'ACTIVE');
