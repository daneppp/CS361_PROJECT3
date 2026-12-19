import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * Contributors: Dane P and Alex M
 * Description: Handles the DriverConnection w/ user credentials for connecting to the db. 
 *              Holds all methods that make contact to db w/ sql. Uses preparedStatements
 *              as needed
 * Known Bugs: N/A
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

    /**
     * This method returns the balance for a given accountNum
     * if there is an associated account with that accountNum
     * 
     * @param accountNum
     * @return
     * @throws SQLException
     */
    public double getBalance(int accountNum) throws SQLException {
        // Create the needed query string
        String sql = "SELECT balance FROM Account WHERE acc_num = ?";

        PreparedStatement ps = conn.prepareStatement(sql);

        // Set the paramater to the users account number
        ps.setInt(1, accountNum);

        // Save the result to a result set
        ResultSet rs = ps.executeQuery();

        double balance = 0.0;

        // If the result set contains any rows get the balance attribute
        if (rs.next()) {
            balance = rs.getDouble("balance");
        }

        rs.close();
        ps.close();

        return balance;
    }

    /**
     * This method gets passed in an accountNum and amount to be deposited into that
     * account
     * It prepares a query to insert this into the AccountTransaction and if any
     * rows
     * were updated it returns true.
     * 
     * @param accountNum
     * @param amount
     * @return
     * @throws SQLException
     */
    public boolean deposit(int accountNum, double amount) throws SQLException {

        // For query we want to insert a new transaction into the AccountTransaction
        // with passed in values
        String sql = "INSERT INTO AccountTransaction (acc_num, description, amount) " +
                "VALUES (?, 'ATM DEPOSIT', ?)";

        PreparedStatement ps = conn.prepareStatement(sql);

        // Assign first parameter to accountNum
        ps.setInt(1, accountNum);
        // Assign second parameter to amount
        ps.setDouble(2, amount);

        // Save the number of rows affected from the update
        int rowsAffected = ps.executeUpdate();

        ps.close();

        // Return true if atleast one row was updated
        if (rowsAffected > 0) {
            return true;
        }
        return false;
    }

    /**
     * This method gets passed in an accountNum and a newPin. It grabs the cust_name
     * row
     * associated with the given accountNum and gets the cust_name associated with
     * that
     * given acc_num
     * 
     * @param accountNum
     * @param newPin
     * @return
     * @throws SQLException
     */
    public boolean pinChange(int accountNum, String newPin) throws SQLException {

        // For query we want update a given row in the BankCustomer table
        // where the customer matches the cust_name associated with the passed in
        // accountNum
        String sql = "UPDATE BankCustomer SET pin = ? " +
                "WHERE cust_name = (SELECT cust_name FROM Account WHERE acc_num = ?)";

        PreparedStatement ps = conn.prepareStatement(sql);

        // Assign first parameter to newPin
        ps.setString(1, newPin);

        // Assign second parameter to accountNum
        ps.setInt(2, accountNum);

        // Save the number of rows affected
        int rowsAffected = ps.executeUpdate();

        ps.close();

        return rowsAffected > 0;
    }

    /*
     * inner class for Transaction: used by miniStatement in ATMActions
     */
    public static class Transaction {

        private final LocalDateTime date;
        private final String description;
        private final double amount;
        private double balanceAfter;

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

        public double getBalanceAfter() {
            return balanceAfter;
        }

        public void setBalanceAfter(double balanceAfter) {
            this.balanceAfter = balanceAfter;
        }
    }

    /**
     * Fetches all of the Transactions for a given account
     * 
     * @param accountNum
     * @return
     * @throws SQLException
     */
    public List<Transaction> getTransactions(int accountNum) throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        // prepare the sql with an input for acc_num
        String sql = "SELECT transaction_timestamp, description, amount " +
                "FROM SuccessfulTransaction " +
                "WHERE acc_num = ? " +
                "AND transaction_timestamp >= NOW() - INTERVAL 30 DAY " +
                "ORDER BY transaction_timestamp DESC, transaction_id DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNum);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    // create a new transaction w/ its timestamp, description, and amount
                    Transaction transaction = new Transaction(
                            rs.getTimestamp("transaction_timestamp").toLocalDateTime(),
                            rs.getString("description"),
                            rs.getDouble("amount"));

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }

    /**
     * This method is in charge of executing a cash withdrawal. The first query inserts a new
     * transaction into the AccountTransaction using passed in accountNum and amount.
     * Then it grabs the newly generated transaction_id for that transaction and 
     * checks to see it isn't in the OverdraftAttempt table, and returns whether or not
     * it was an overdraft
     * @param accountNum
     * @param amount
     * @return
     * @throws SQLException
     */
    public boolean cashWithdrawal(int accountNum, double amount) throws SQLException {
        // Here we need a query that inserting a new transaction into the 
        // AccountTransaction table where the description is withdrawl, and 
        // acc_num and amount values are passed in.
        String sql = "INSERT INTO AccountTransaction (acc_num, description, amount) " +
                    "VALUES (?, 'ATM WITHDRAWAL', ?)";

        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        // Set first parameter to accountNum
        ps.setInt(1, accountNum);
        // Set second parameter to -amount because we are taking money out
        ps.setDouble(2, -amount);

        ps.executeUpdate();

        // Retrieve the generated transaction id
        ResultSet rs = ps.getGeneratedKeys();

        rs.next();
        // Save the generated transaction id into int
        int transactionId = rs.getInt(1);

        rs.close();
        ps.close();

        // Create query that checks if the transaction id was an overdraft attempt
        String overdraftSql = "SELECT * FROM OverdraftAttempt WHERE transaction_id = ?";

        PreparedStatement overdraftPs = conn.prepareStatement(overdraftSql);

        // Set parameter to the new transactionId
        overdraftPs.setInt(1, transactionId);

        // Save the results from executing the query
        ResultSet overdraftRs = overdraftPs.executeQuery();

        // If there was a row returned, mark that it was an overdraft
        boolean isOverdraft = overdraftRs.next();

        overdraftRs.close();
        overdraftPs.close();

        return !isOverdraft;
    }
}
