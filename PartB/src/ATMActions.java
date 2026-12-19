import java.sql.SQLException;
import java.util.List;
/*
 * Contributors: Dane P and Alex M
 * Description: Handles the logic for the atm actions: 
                userAuthenticated, balanceInquiry, miniStatement,
                deposit, cashWithdrawl, pinChange
 * Known Bugs: N/A
 */

public class ATMActions {

    // private and final because we a constant with restricted access 
    private final ATMDB db;
    private int accountNum;

    //
    public ATMActions(ATMDB db) {
        this.db = db;
    }

    public boolean userAuthenticated(String accountNum, String pin) throws SQLException {

        int number;
        // Make sure the account num value is an int or valid
        try {
            number = Integer.parseInt(accountNum);
        } catch (NumberFormatException e) {
            return false;
        }
        // Check that the credentials are correct
        if (db.authenticate(number, pin)) {
            this.accountNum = number;
            return true;
        }
        return false;
    }

    /**
     * This method calls to get the balance from a given accountNum
     * 
     * @return
     * @throws SQLException
     */
    public double balanceInquiry() throws SQLException {
        return db.getBalance(accountNum);
    }

    /**
     * Gets the balance for transactions for a given account. Returns the list of
     * transactions to be displayed
     * 
     * @return
     * @throws SQLException
     */
    public List<ATMDB.Transaction> miniStatement() throws SQLException {

        List<ATMDB.Transaction> transactions = db.getTransactions(accountNum);

        double curBalance = balanceInquiry();
        for (ATMDB.Transaction transaction : transactions) {

            // set the balance for the transaction and recalculate the curBalance
            transaction.setBalanceAfter(curBalance);
            curBalance -= transaction.getAmount();
        }

        return transactions;

    }

    /**
     * This method takes an ammount and passes in the amount
     * to be deposited.
     * 
     * @param amount
     * @return
     * @throws SQLException
     */
    public boolean deposit(double amount) throws SQLException {
        // Return false if amout is less than or equal to 0
        if (amount <= 0) {
            return false;
        }
        return db.deposit(accountNum, amount);
    }

    /**
     * This method gets passed in an amount to be withdrawn.
     * It checks that the amount isn't negative or 0.
     * @param amount
     * @return
     * @throws SQLException
     */
    public boolean cashWithdrawal(double amount ) throws SQLException {
        
        if (amount <= 0) {
            return false;
        }

        return db.cashWithdrawal(accountNum, amount);
    }

    /**
     * This method takes in a newPin and confirmedPin and validates they are equal,
     * and
     * that the new pin is a correct length before changing the pin to newPin.
     * 
     * @param newPin
     * @param confirmedPin
     * @return
     * @throws SQLException
     */
    public boolean pinChange(String newPin, String confirmedPin) throws SQLException {

        // Make sure both pins are equal
        if (!newPin.equals(confirmedPin)) {
            return false;
        }
        // Make sure newPin is 4 digits
        if (newPin.length() != 4) {
            return false;
        }
        return db.pinChange(accountNum, newPin);
    }
}
