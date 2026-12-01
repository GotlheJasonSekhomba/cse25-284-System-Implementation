import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:karlos_bank.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initializeDatabase() {
        String createCustomers = """
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id TEXT PRIMARY KEY,
                    first_name TEXT NOT NULL,
                    surname TEXT NOT NULL,
                    address TEXT,
                    phone TEXT,
                    email TEXT UNIQUE
                );
                """;

        String createAccounts = """
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id TEXT NOT NULL,
                    account_type TEXT NOT NULL,
                    balance REAL NOT NULL,
                    branch TEXT NOT NULL,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
                );
                """;

        String createTransactions = """
                CREATE TABLE IF NOT EXISTS transactions (
                    tx_id TEXT PRIMARY KEY,
                    account_number TEXT NOT NULL,
                    tx_type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    description TEXT,
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number)
                );
                """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(createCustomers);
            stmt.execute(createAccounts);
            stmt.execute(createTransactions);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database: " + e.getMessage(), e);
        }
    }

    public void saveCustomer(String customerId, String firstName, String surname,
                             String address, String phone, String email) {
        String sql = "INSERT OR REPLACE INTO customers(customer_id, first_name, surname, address, phone, email) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            pstmt.setString(2, firstName);
            pstmt.setString(3, surname);
            pstmt.setString(4, address);
            pstmt.setString(5, phone);
            pstmt.setString(6, email);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving customer: " + e.getMessage(), e);
        }
    }

    public void saveCustomer(Customer c) {
        String fullName = c.getFullName() == null ? "" : c.getFullName().trim();
        String[] parts = fullName.split("\\s+", 2);
        String firstName = parts.length > 0 ? parts[0] : "";
        String surname = parts.length > 1 ? parts[1] : "";
        saveCustomer(c.getCustomerId(), firstName, surname, "", "", c.getEmail());
    }

    public void saveAccount(String accountNumber, String customerId, String accountType,
                            double balance, String branch) {
        String sql = "INSERT OR REPLACE INTO accounts(account_number, customer_id, account_type, balance, branch) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.setString(2, customerId);
            pstmt.setString(3, accountType);
            pstmt.setDouble(4, balance);
            pstmt.setString(5, branch);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving account: " + e.getMessage(), e);
        }
    }

    public void updateAccountBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating balance: " + e.getMessage(), e);
        }
    }

    public void recordTransaction(String txId, String accountNumber, String txType,
                                  double amount, String description) {
        String sql = "INSERT OR REPLACE INTO transactions(tx_id, account_number, tx_type, amount, description) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, txId);
            pstmt.setString(2, accountNumber);
            pstmt.setString(3, txType);
            pstmt.setDouble(4, amount);
            pstmt.setString(5, description);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error recording transaction: " + e.getMessage(), e);
        }
    }

    public void deleteCustomerById(String customerId) {
        String deleteTx = "DELETE FROM transactions WHERE account_number IN (SELECT account_number FROM accounts WHERE customer_id = ?)";
        String deleteAcc = "DELETE FROM accounts WHERE customer_id = ?";
        String deleteCust = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement p1 = conn.prepareStatement(deleteTx);
                 PreparedStatement p2 = conn.prepareStatement(deleteAcc);
                 PreparedStatement p3 = conn.prepareStatement(deleteCust)) {

                p1.setString(1, customerId);
                p1.executeUpdate();

                p2.setString(1, customerId);
                p2.executeUpdate();

                p3.setString(1, customerId);
                p3.executeUpdate();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting customer from DB: " + e.getMessage(), e);
        }
    }

    public boolean customerExistsInDb(String customerId) {
        String sql = "SELECT 1 FROM customers WHERE customer_id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking customer: " + e.getMessage(), e);
        }
    }
}
