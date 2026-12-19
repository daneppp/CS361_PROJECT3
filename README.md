In true “README” fashion, provide me with a brief description of your overall
solution and associated file structure (e.g., if you use more than just ATM.java,
how did you break it up). Familiarize me with your solution and your code.

Description of solution/file structure: 

We are using a traditional ui, logic, db separation structure between 3 classes: ATM, ATMActions, and ATMDB. 

ATM runs the entire program with main. It handles the UI for displaying the atm and withdrawal menus. It calls methods from ATMActions with any arguments needed.
Methods: login, startATM, displayATMOptions, displayWithdrawalOptions, displayMiniStatement

ATMActions processes the calls and handles the logic for each atm action/option. Each instance of ATMActions has a db and makes calls using it to handle actual sql.
Methods: userAuthenticated, balanceInquiry, miniStatement, deposit, cashWithdrawl, pinChange

ATMDB holds the driver connection using the user's credentials, as well as any sql needed for method calls from ATMActions. We also have an inner class in it, Transaction, that gets used by miniStatement for ease of access when printing the table. 
Methods/Helper Methods: close, authenticate, getBalance, deposit, pinChange, getTransactions

Methods in Inner Class, Transaction: getDate, getDescription, getAmount, getBalanceAfer, setBalanceAfter



Let me know the state of each part of your project. Is it completed and welltested? Is it incomplete and not tested? Provide me with an accurate description of the state of each part of your project:

Part A #1: The trigger is completed and tested. I made a successful withdrawal and deposit, and then made an attempted withdrawal that would trigger the OverdraftAttempt, which logged the result.

Part A #2: The view is completed and tested, but I didn't test extensively. I believe using a  NOT IN () subquery is enough to prevent any nulls from appearing in SuccessfulTransactions, but I'm not totally sure. 

Part A #3: The procedure is completed and tested. The interest rates I checked matched what was expected and no accounts interest rates were double calculated.

Part A #4: Completed and successfully tested the pay_accrued_interest stored procedure. Interest transactions are created correctly, and accrued interest is reset to zero. Balance updates still need to be tested once the trigger is implemented.

Part B #5: Configured and successfully tested the database connection. Implemented user authentication and verified that users can log in with valid account credentials. The Balance Inquiry, MiniStatement, Deposit, Cash Withdrawal, and Pin Change options have been implemented and tested. 
The balance inquiry shows the correct baalnce for the associated account number and pin.
The mini statement shows the account's transaction from the last 30 days in a printed table.
The deposit option successfully prompts a deposit amount to be entered, and reject 0 and negative values. 
The cash withdrawal successfully prompts 6 different options to choose from like the handout requested. And it successfully withdraws the amount selected. 
The pin change option rejects any pin changes where the new pin and confirm pin arent the same, as well as any pins that aren't length 4.
The quit option successfully prints Exiting ATM, and ends the program execution.


