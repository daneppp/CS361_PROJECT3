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
