import java.sql.*;
import java.time.LocalDateTime;

/*
 * Contributors: Dane P and Alex M
 * Description:
 * Known Bugs:
 */

public class ATMDB implements AutoCloseable {

    private Connection conn;

    /*
     * Creates the connection to the db using the user's credentials
     */
    public ATMDB() throws SQLException {
        conn = DriverManager.getConnection(
                Login.URL + Login.DB,
                Login.USER,
                Login.PASSWORD);
    }

    // closes the connection
    @Override
    public void close() throws SQLException {
        conn.close();
    }

    // Checks if the account number and pin belong to the same customer
    public boolean authenticate(int accountNum, String pin) throws SQLException {

        // Join BankCustomer and Account to access the account number and pin 
        String sql = "SELECT * FROM Account " +
                    "JOIN BankCustomer USING (cust_name) " +
                    "WHERE acc_num = ? AND pin = ?";

        // Assign previuos query to preparedStatement object
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setInt(1, accountNum);
        ps.setString(2, pin);

        // Execute the query with the users input
        ResultSet rs = ps.executeQuery();

        // If there is a matching row the user is authenticated
        boolean authenticated = rs.next();

        rs.close();
        ps.close();

        return authenticated;
    }
    
    /*
    * inner class for Transaction: used by miniStatement in ATMActions
    */
    public static class Transaction {

        private final LocalDateTime date;
        private final String description;
        private final double amount;

        public Transaction(LocalDateTime date, String description, double amount) {
            this.date = date;
            this.description = description;
            this.amount = amount;
        }

        public LocalDateTime getDate() {
            return date;
        }

        public String getDescription() {
            return description;
        }

        public double getAmount() {
            return amount;
        }
    }
}
