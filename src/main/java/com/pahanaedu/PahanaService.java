package com.pahanaedu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * Service class for managing the Pahana Edu online billing system.
 * This class handles all database interactions for customers, items, and bills.
 */
@Service
public final class PahanaService {

    // Database connection URL for SQLite
    private static final String DB_URL = "jdbc:sqlite:pahana.db";

    public PahanaService() {
        createTables();
        insertInitialUser();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void createTables() {
        String customerSql = "CREATE TABLE IF NOT EXISTS customer (" +
                "account_number TEXT NOT NULL PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "address TEXT NOT NULL," +
                "phone TEXT NOT NULL," +
                "units_consumed INTEGER NOT NULL" +
                ");";

        String itemSql = "CREATE TABLE IF NOT EXISTS item (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "price REAL NOT NULL" +
                ");";

        String billSql = "CREATE TABLE IF NOT EXISTS bill (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "account_number TEXT NOT NULL," +
                "total_amount REAL NOT NULL," +
                "generated_date TEXT NOT NULL," +
                "FOREIGN KEY(account_number) REFERENCES customer(account_number)" +
                ");";

        String billItemSql = "CREATE TABLE IF NOT EXISTS bill_item (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "bill_id INTEGER NOT NULL," +
                "item_id INTEGER NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "FOREIGN KEY(bill_id) REFERENCES bill(id)," +
                "FOREIGN KEY(item_id) REFERENCES item(id)" +
                ");";

        String userSql = "CREATE TABLE IF NOT EXISTS users (" +
                "username TEXT NOT NULL PRIMARY KEY," +
                "password TEXT NOT NULL" +
                ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(customerSql);
            stmt.execute(itemSql);
            stmt.execute(billSql);
            stmt.execute(billItemSql);
            stmt.execute(userSql);
            System.out.println("All database tables created successfully.");
        } catch (SQLException e) {
            System.err.println("Error creating database tables: " + e.getMessage());
        }
    }

    private void insertInitialUser() {
        String countSql = "SELECT COUNT(*) FROM users";
        String insertSql = "INSERT INTO users(username, password) VALUES(?,?)";

        try (Connection conn = connect();
             Statement countStmt = conn.createStatement();
             ResultSet rs = countStmt.executeQuery(countSql)) {

            if (rs.getInt(1) == 0) {
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, "123"); // default password
                    pstmt.executeUpdate();
                    System.out.println("Default user 'admin' inserted successfully.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error inserting initial user: " + e.getMessage());
        }
    }

    // ---------------- USER ----------------
    public boolean validateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Error validating user: " + e.getMessage());
            return false;
        }
    }

    // ---------------- CUSTOMER ----------------
    public void addCustomer(String accountNumber, String name, String address,
                            String phone, int unitsConsumed) throws SQLException {
        String sql = "INSERT INTO customer(account_number, name, address, phone, units_consumed) VALUES(?,?,?,?,?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.setString(2, name);
            pstmt.setString(3, address);
            pstmt.setString(4, phone);
            pstmt.setInt(5, unitsConsumed);
            pstmt.executeUpdate();
        }
    }

    public Optional<Customer> getCustomerByAccountNumberOptional(String accountNumber) {
        String sql = "SELECT * FROM customer WHERE account_number = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Customer customer = new Customer();
                customer.setAccountNumber(rs.getString("account_number"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setPhone(rs.getString("phone"));
                customer.setUnitsConsumed(rs.getInt("units_consumed"));
                return Optional.of(customer);
            }
        } catch (SQLException e) {
            System.err.println("Error getting customer by account number: " + e.getMessage());
        }
        return Optional.empty();
    }

    // This method is now used by the MainController to get the customer directly.
    public Customer getCustomerByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM customer WHERE account_number = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Customer customer = new Customer();
                customer.setAccountNumber(rs.getString("account_number"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setPhone(rs.getString("phone"));
                customer.setUnitsConsumed(rs.getInt("units_consumed"));
                return customer;
            } else {
                // Return null if not found instead of throwing an exception,
                // to match the previous controller's null check logic.
                // NOTE: It is often better to throw a specific exception here.
                return null;
            }
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer();
                customer.setAccountNumber(rs.getString("account_number"));
                customer.setName(rs.getString("name"));
                customer.setAddress(rs.getString("address"));
                customer.setPhone(rs.getString("phone"));
                customer.setUnitsConsumed(rs.getInt("units_consumed"));
                customers.add(customer);
            }
        }
        return customers;
    }

    /**
     * Deletes a customer by their account number.
     * This method is new and handles the database operation for customer deletion.
     */
    public void deleteCustomer(String accountNumber) throws SQLException {
        String sql = "DELETE FROM customer WHERE account_number = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.executeUpdate();
        }
    }

    // ---------------- ITEM ----------------
    public void addItem(String name, double price) throws SQLException {
        String sql = "INSERT INTO item(name, price) VALUES(?,?)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setDouble(2, price);
            pstmt.executeUpdate();
        }
    }

    public Item getItemById(int itemId) throws SQLException {
        String sql = "SELECT * FROM item WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setPrice(rs.getDouble("price"));
                return item;
            }
        }
        throw new SQLException("Item not found with id: " + itemId);
    }

    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM item";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setPrice(rs.getDouble("price"));
                items.add(item);
            }
        }
        return items;
    }

    public void deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM item WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            pstmt.executeUpdate();
        }
    }

    // ---------------- BILL ----------------
    /**
     * Corrected method to accept List<Integer> for itemIds and quantities,
     * calculate the total, and then save the bill.
     */
    public Bill saveBill(String accountNumber, List<Integer> itemIds, List<Integer> quantities) throws SQLException {
        Bill bill = new Bill();
        double totalAmount = 0.0;

        // Calculate the total amount first
        for (int i = 0; i < itemIds.size(); i++) {
            Item item = getItemById(itemIds.get(i));
            totalAmount += item.getPrice() * quantities.get(i);
        }

        String billSql = "INSERT INTO bill (account_number, total_amount, generated_date) VALUES (?, ?, ?)";
        String billItemSql = "INSERT INTO bill_item (bill_id, item_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false); // Start transaction

            try (PreparedStatement billStmt = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
                billStmt.setString(1, accountNumber);
                billStmt.setDouble(2, totalAmount);
                billStmt.setString(3, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                billStmt.executeUpdate();

                try (ResultSet generatedKeys = billStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        bill.setId(generatedKeys.getInt(1));
                    } else {
                        throw new SQLException("Failed to get generated bill ID.");
                    }
                }
            }

            try (PreparedStatement billItemStmt = conn.prepareStatement(billItemSql)) {
                for (int i = 0; i < itemIds.size(); i++) {
                    billItemStmt.setInt(1, bill.getId());
                    billItemStmt.setInt(2, itemIds.get(i));
                    billItemStmt.setInt(3, quantities.get(i));
                    billItemStmt.addBatch();
                }
                billItemStmt.executeBatch();
            }

            conn.commit(); // Commit transaction
            bill.setAccountNumber(accountNumber);
            bill.setTotalAmount(totalAmount);
            bill.setGeneratedDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        } catch (SQLException e) {
            System.err.println("Transaction failed: " + e.getMessage());
            try (Connection conn = connect()) {
                conn.rollback(); // Rollback on error
            } catch (SQLException ex) {
                System.err.println("Rollback failed: " + ex.getMessage());
            }
            throw e;
        }
        return bill;
    }

    public Bill getBillById(int billId) throws SQLException {
        String sql = "SELECT * FROM bill WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, billId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Bill bill = new Bill();
                bill.setId(rs.getInt("id"));
                bill.setAccountNumber(rs.getString("account_number"));
                bill.setTotalAmount(rs.getDouble("total_amount"));
                bill.setGeneratedDate(rs.getString("generated_date"));
                return bill;
            }
        }
        throw new SQLException("Bill not found with id: " + billId);
    }

    public List<Map<String, Object>> getBillItemsByBillId(int billId) throws SQLException {
        List<Map<String, Object>> billItems = new ArrayList<>();
        String sql = "SELECT bi.item_id, bi.quantity, i.name, i.price " +
                "FROM bill_item bi JOIN item i ON bi.item_id = i.id WHERE bi.bill_id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, billId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("itemId", rs.getInt("item_id"));
                map.put("name", rs.getString("name"));
                map.put("quantity", rs.getInt("quantity"));
                map.put("price", rs.getDouble("price"));
                map.put("subtotal", rs.getDouble("price") * rs.getInt("quantity"));
                billItems.add(map);
            }
        }
        return billItems;
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bill ORDER BY generated_date DESC";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Bill bill = new Bill();
                bill.setId(rs.getInt("id"));
                bill.setAccountNumber(rs.getString("account_number"));
                bill.setTotalAmount(rs.getDouble("total_amount"));
                bill.setGeneratedDate(rs.getString("generated_date"));
                bills.add(bill);
            }
        }
        return bills;
    }
}
