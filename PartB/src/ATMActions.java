import java.sql.SQLException;
import java.util.List;
/*
 * Contributors: Dane P and Alex M
 * Description: Handles the logic for the atm actions: 
                userAuthenticated, balanceInquiry, miniStatement,
                deposit, cashWithdrawl, pinChange
 * Known Bugs:
 */


public class ATMActions {

    //private and final because we need to restrict access and want it to be a constant
    private final ATMDB db;

    //
    public ATMActions(ATMDB db) {
        this.db = db;
    }
    
    public boolean userAuthenticated(String accountNum, String pin) throws SQLException {

        return false;
    }

    //
    public double balanceInquiry() throws SQLException {

        return 0.0;
    }

    //needs to be formatted in a table using printf
    public List<ATMDB.Transaction> miniStatement() throws SQLException {

        return List.of();
    }

    //keep all values rounded to 2 decimal
    //System.out.printf("$%,.2f%n", balance);

    public boolean deposit(double amount) throws SQLException {

        return true;
    }

    public boolean cashWithdrawal(double amount ) throws SQLException {

        return true;
    }

    public boolean pinChange(String newPin, String confirmedPin) throws SQLException {

        return true;
    }
}
