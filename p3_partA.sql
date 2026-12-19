/*
1. (10 pts) Write a trigger called UpdateAccountOrOverdraft to update an account's
balance when a new transaction occurs, unless the transaction is an overdraft attempt in
which the customer tried to spend more money than is in that customer's account. In the
case of an overdraft, do not update the account balance, and instead insert a record of the
attempt along with the value of the account balance at the time of the attempt.
*/
DROP TRIGGER IF EXISTS UpdateAccountOrOverdraft;
DELIMITER //
CREATE TRIGGER UpdateAccountOrOverdraft 
    AFTER INSERT
    ON AccountTransaction
    FOR EACH ROW 
    BEGIN
    DECLARE current_balance DECIMAL(12,4);
     
    -- fetch the balance from the account
    SELECT balance INTO current_balance
    FROM Account 
    WHERE acc_num = NEW.acc_num;

    -- update succeeds, update the balance of the account
    IF(current_balance + NEW.amount >= 0) THEN 

    UPDATE Account 
    SET balance = balance + NEW.amount
    WHERE acc_num = NEW.acc_num;
    
    -- the update results in an overdraft; log the attempt 
    ELSE 
        INSERT INTO OverdraftAttempt(transaction_id, balance)
        VALUES (NEW.transaction_id, current_balance);
    END IF;
    END //
DELIMITER ; 

-- successful withdrawal
-- INSERT INTO AccountTransaction (acc_num, description, amount)
-- VALUES (1, 'ATM WITHDRAWAL', -300.00);

-- successful deposit
-- INSERT INTO AccountTransaction (acc_num, description, amount)
-- VALUES (1, 'ATM DEPOSIT', 3000.00);

-- trigger the OverdraftAttempt, log it
-- INSERT INTO AccountTransaction (acc_num, description, amount)
-- VALUES (1, 'ATM WITHDRAWAL', -10000.00);


/*
2. (5 pts) Create a view called SuccessfulTransaction that only shows transactions that
were not overdraft attempts.
*/
DROP VIEW IF EXISTS SuccessfulTransaction;

CREATE VIEW SuccessfulTransaction AS 
SELECT transaction_id, acc_num, amount, transaction_timestamp, description
FROM AccountTransaction
WHERE transaction_id NOT IN (
    SELECT transaction_id 
    FROM OverdraftAttempt);

/*
3. (20 pts) Write a stored procedure called compound_interest that can be called daily to
compute compounded interest for each savings account and add it to that savings
account's accrued interest. Note the following:
a. Even if the account’s balance stays the same, each day the interest amount should
increase more than the day before (because the principal should include already
accrued interest, as described above).
b. New accounts (i.e., new in the past day) will not have any accrued interest yet.
(The accrued interest table keeps track of a sum of interest earned for each savings
account until the bank pays that amount in the form of a transaction.)
c. (You can assume this stored procedure will be called daily. You do not have to
worry about making it be called daily.)
*/
DROP PROCEDURE IF EXISTS compound_interest;
DELIMITER //
CREATE PROCEDURE compound_interest()
BEGIN 

    -- only get accounts that havent been inserted with updated interest yet
    -- AND initialize accounts with no accrued interest w/ 0
    INSERT INTO AccruedInterest (acc_num, interest)
    SELECT acc_num, 0
    FROM Account
    WHERE type = 'savings'
    AND acc_num NOT IN (
        SELECT acc_num
        FROM AccruedInterest
    );

    -- update the interest using: the original interest, balance and new interest rate
    UPDATE AccruedInterest AS AI
    JOIN Account AS A USING (acc_num)
    SET AI.interest = AI.interest + (A.balance + AI.interest) * (A.interest_rate / 100 / 365)
    WHERE A.type = 'savings';

END 
//

DELIMITER ;


/*
4. (15 pts) Write a stored procedure called pay_accrued_interest that can be called
monthly to credit each savings account with the amount of that account's accrued interest
for that month. These transactions should have the description "INTEREST CREDIT". The
stored procedure should also then set the accrued interest amount for each savings
account back to zero, starting over for the next month.
*/
DROP PROCEDURE IF EXISTS pay_accrued_interest;
DELIMITER //
CREATE PROCEDURE pay_accrued_interest()
BEGIN

    INSERT INTO AccountTransaction (acc_num, description, amount)
    SELECT acc_num, 'INTEREST CREDIT', interest
    FROM AccruedInterest;

    UPDATE AccruedInterest
    SET interest = 0;

END //
DELIMITER ;