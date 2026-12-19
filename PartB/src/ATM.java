import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.sql.SQLException;

/*
 * Contributors: Dane P and Alex M
 * Description: Handles displaying the atm menu, withdrawal menu, login, and mini statement
 * Known Bugs: N/A
 */

public class ATM {

    public static void main(String[] args) {

        try (
                Scanner in = new Scanner(System.in)) {

            // instantiate the db and the atm, pass the atm the db
            ATMDB db = new ATMDB();
            ATMActions atm = new ATMActions(db);

            // call login for using the atm and scanner; takes in users login details
            login(atm, in);

            // if login successful, prompt atm menu and start atm option process
            startATM(atm, in);

        } catch (SQLException e) {
            System.err.println("Failed to interact with the database: " + e.getMessage());
            System.err.println("sql state: " + e.getSQLState());
            // lookup sql state errors if they occur
        }
    }

    /**
     * users must have their account num and pin to login. calls userAuthenticated
     * in ATMActions with their info
     * 
     * @param atm
     * @param in
     * @throws SQLException
     */
    public static void login(ATMActions atm, Scanner in) throws SQLException {

        boolean authenticated;

        do {
            System.out.print("Enter account number: ");
            String accountNumber = in.nextLine();

            System.out.print("Enter PIN: ");
            String pin = in.nextLine();

            authenticated = atm.userAuthenticated(accountNumber, pin);

            if (!authenticated) {
                System.out.println("Invalid account number or PIN.");
            }

        } while (!authenticated);
    }

    /**
     * Prints the display options, calls the designated atm option/action method for
     * each case
     * 
     * @param atm
     * @param in
     * @throws SQLException
     */
    public static void startATM(ATMActions atm, Scanner in) throws SQLException {

        int atmAction = 0;

        do { // verify the input is a valid int
            displayATMOptions();
            if (!in.hasNextInt()) {
                System.out.println("Please enter a valid integer.");
                in.nextLine();
                continue;
            }

            atmAction = in.nextInt();
            in.nextLine();

            switch (atmAction) {
                case 1: // balance Inquiry
                    System.out.printf("Balance: $%,.2f%n", atm.balanceInquiry());
                    break;

                case 2: // mini Statement
                    displayMiniStatement(atm);
                    break;

                case 3: // deposit
                    System.out.print("Enter deposit amount: ");

                    if (atm.deposit(in.nextDouble())) {
                        System.out.println("Deposit successful.");
                    } else {
                        System.out.println("Deposit failed.");
                    }

                    in.nextLine();
                    break;

                case 4: // withdrawal
                    displayWithdrawalOptions(atm, in);
                    break;

                case 5: // pin change
                    System.out.print("Enter new PIN: ");
                    String newPin = in.nextLine();

                    System.out.print("Confirm new PIN: ");
                    String confirmedPin = in.nextLine();

                    if (atm.pinChange(newPin, confirmedPin)) {
                        System.out.println("PIN successfully changed.");
                    } else {
                        System.out.println("PIN change failed.");
                    }
                    break;

                case 6: // exit
                    System.out.println("Exiting ATM.");
                    break;

                default:
                    System.out.println("Only inputs of 1-6 are valid.");
                    break;
            }

        } while (atmAction != 6);
    }

    /**
     * Prints formatted atm options from a String[]
     */
    public static void displayATMOptions() {
        String[] atmOptions = { "Balance Inquiry", "Mini Statement", "Deposit",
                "Cash Withdrawl", "Pin Change", "Quit" };

        System.out.println("\nATM Options:");

        for (int i = 0; i < atmOptions.length; i++) {
            System.out.printf("%d %2s%n", i + 1, atmOptions[i]);
        }

        System.out.println("Select an atm option: ");

    }

    /**
     * Need a separate menu for withdrawing money
     * @param atm
     * @param in
     * @throws SQLException
     */
    public static void displayWithdrawalOptions(ATMActions atm, Scanner in) throws SQLException {

        double[] withdrawalAmounts = { 20, 40, 60, 100, 150 };
        double amount;

        for (int i = 0; i < withdrawalAmounts.length; i++) {
            System.out.printf("%d. $%.0f%n", i + 1, withdrawalAmounts[i]);
        }

        System.out.println("6. OTHER");
        System.out.print("Select an option: ");

        // validate menu input
        if (!in.hasNextInt()) {
            System.out.println("Please enter a valid integer.");
            in.nextLine();
            return;
        }

        int choice = in.nextInt();
        in.nextLine();

        // verify the choice is within bounds
        if (choice >= 1 && choice <= 5) {
            amount = withdrawalAmounts[choice - 1];

        } else if (choice == 6) {
            System.out.print("Enter withdrawal amount: ");

            // validate custom amount input
            if (!in.hasNextDouble()) {
                System.out.println("Invalid withdrawal amount.");
                in.nextLine();
                return;
            }

            amount = in.nextDouble();
            in.nextLine();

        } else {
            System.out.println("Invalid withdrawal option.");
            return;
        }

        // successful withdrawal
        if (atm.cashWithdrawal(amount)) {
            System.out.printf("Here is your $%,.2f%n", amount);
        } else {
            System.out.println("Withdrawal cannot be completed.");
        }
    }

    /**
     * Takes the list of transactions from the last 30 days and formats them in
     * this order: date, description, amount, balance
     * 
     * @param atm
     * @throws SQLException
     */
    public static void displayMiniStatement(ATMActions atm) throws SQLException {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");

        List<ATMDB.Transaction> transactions = atm.miniStatement();

        if (transactions.isEmpty()) {
            System.out.println("No transactions in 30 the last 30 days.");
            return;
        }

        // print the headers/column names for the table
        System.out.println("\nMini Statement from last 30 days");
        System.out.printf("%-12s %-20s %15s %18s%n",
                "Date", "Description", "Amount", "Balance");

        System.out.println("\n");

        // iterate through all transactions and display the withdrawal or deposit
        // amount using -/+ from the balance
        for (ATMDB.Transaction transaction : transactions) {

            String sign = transaction.getAmount() < 0 ? "-" : "+";

            String amount = String.format("%s$%,.2f",
                    sign, Math.abs(transaction.getAmount()));

            String balance = String.format("$%,.2f",
                    transaction.getBalanceAfter());

            System.out.printf("%-12s %-25s %15s %18s%n",
                    transaction.getDate().format(formatter),
                    transaction.getDescription(),
                    amount,
                    balance);
        }
    }

}
