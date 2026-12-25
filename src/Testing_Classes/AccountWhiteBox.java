package Testing_Classes;

import Classes.Account;
import Classes.TransactionProcessor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountWhiteBox {

 //////////////////////////////////////// Deposit /////////////////////////////////////////////////////////////////
    @ParameterizedTest(name = "deposit_branch: status={0}, amount={1} -> expectedResult{2}, expectedBalance{3}")
    @CsvSource({
            "Closed,   100, false, 500", // if is false
            "Verified,  100, true,  600" // if is true
            // branches covered (100%)
    })
    public void test_Branch_Deposit(String status, double amount, boolean expectedResult, double expectedBalance) {

        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.deposit(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest(name = "deposit_condition: status={0}, amount={1} -> expectedResult{2}, expectedBalance{3}")
    @CsvSource({
            "Closed,   100, false, 500", // T,X
            "Verified,  0, false, 500", // F,T
            "Verified, 100, true,  600"  // F,F
            // 100% condition coverage (be aware that T,T combination can't be tested in code as when first operand is T the second operand isn't evaluated)
    })
    public void test_condition_Deposit(String status, double amount, boolean expectedResult, double expectedBalance) {

        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.deposit(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest(name = "deposit_path: status={0}, amount={1} -> expectedResult{2}, expectedBalance{3}")
    @CsvSource({
            "Closed, 50, false, 500", // Path 1 (1 -> 2 -> 3 -> 6)
            "Open, 50, true, 550" // Path 2 (1 -> 2 -> 4 -> 5 -> 6)
    })
    public void test_path_Deposit(String status, double amount, boolean expectedResult, double expectedBalance) {

        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.deposit(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance());
    }

 ///////////////////////////////////////////////// Withdraw /////////////////////////////////////////////////////////////////

    @ParameterizedTest(name = "withdraw_branch: status={0}, amount={1} -> expectedResult{2}, expectedBalance{3}")
    @CsvSource({
        "Closed,    100, false, 500", // first if is true
        "Verified,  100, true,  400", // first if is false, second if is false
        "Verified,  600, false, 500"  // first if is false, second if is true
        // 100% branch coverage
    })
    public void test_Branch_Withdraw(String status, double amount, boolean expectedResult, double expectedBalance) {
        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.withdraw(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance());
    }


    @ParameterizedTest(name = "withdraw_condition: status={0}, amount={1} -> expectedResult{2}, expectedBalance{3}")
    @CsvSource({
            "Closed,     100, false, 500", // T, X, X, x
            "Verified,   100, true,  400", // F, F, F, F
            "Suspended,  100, false, 500", // F, T, X, x
            "Verified,     0, false, 500", // F, F, T, X
            "Verified,   600, false, 500"  // F, F, F, T
            // 100% condition coverage
    })
    public void test_condition_Withdraw(String status, double amount, boolean expectedResult, double expectedBalance) {

        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.withdraw(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance());
    }



    @ParameterizedTest(name = "withdraw_path: status={0}, amount={1} -> expectedResult={2}, expectedBalance={3}")
    @CsvSource({
            "Closed, 50,  false, 500", // Path 1 (1 -> 2 -> 3 -> 8)
            "Open,   600, false, 500", // Path 2 (1 -> 2 -> 4 -> 5 -> 8)
            "Open,   50,  true,  450"  // Path 3 (1 -> 2 -> 4 -> 6 -> 7 -> 8)
    })
    public void test_path_Withdraw(String status, double amount, boolean expectedResult, double expectedBalance) {

        Account account = new Account("ACC-1001", 500, status);

        boolean result = account.withdraw(amount);

        assertEquals(expectedResult, result);
        assertEquals(expectedBalance, account.getBalance(), 0.001);
    }


    ///////////////////////////////////////////////// TransactionProcessor.validateTransactionMetrics  /////////////////////////////////////////////////////////////////

    @ParameterizedTest(name = "transaction_branch: status={0}, amount={1}, creditScore={2} -> expectedResult{3}")
    @CsvSource({
            "Closed,     100, 700, false", // if 1 is true
            "Verified,   100, 700, true",  // if 1 is false, if 2 is false, if 3 is false, if 4 is false
            "Verified,     0, 700, false", // if 2 is true
            "Suspended,  150, 700, false", // if 3 is true
            "Verified,   600, 500, false"  // if 4 is true
            // Both outcomes of all four if statements covered (100% branch coverage)
    })
    public void test_Branch_TransactionProcessor(String status, double amount, int creditScore, boolean expectedResult) {

        boolean result = TransactionProcessor.validateTransactionMetrics(amount, 500, status, creditScore);

        assertEquals(expectedResult, result);
    }



    @ParameterizedTest(name = "transaction_condition: status={0}, amount={1}, creditScore={2} -> expectedResult{3}")
    @CsvSource({
            "Closed,     100, 700, false", // T, X, X, X, X, X
            "Verified,   100, 700, true",  // F, F, F, X, F, X
            "Verified,     0, 700, false", // F, T, X, X, X, X
            "Suspended,  100, 700, true",  // F, F, T, F, F, X
            "Suspended,  150, 700, false", // F, F, T, T, X, X
            "Verified,   600, 500, false", // F, F, F, X, T, T
            "Verified,   500, 500, true"   // F, F, F, X, T, F
            // 100% condition coverage
    })
    public void test_condition_TransactionProcessor(String status, double amount, int creditScore, boolean expectedResult) {

        boolean result = TransactionProcessor.validateTransactionMetrics(amount, 500, status, creditScore);

        assertEquals(expectedResult, result);
    }


    @ParameterizedTest(name = "validateMetrics_path: amount={0}, status={1}, creditScore={2} -> expectedResult={3}")
    @CsvSource({
            "50,  Closed,    700, false", // Path 1 (1 -> 2 -> 3 -> 11)
            "0,   Open,      700, false", // Path 2 (1 -> 2 -> 4 -> 5 -> 11)
            "150, Suspended, 700, false", // Path 3 (1 -> 2 -> 4 -> 6 -> 7 -> 11)
            "600, Open,      550, false", // Path 4 (1 -> 2 -> 4 -> 6 -> 8 -> 9 -> 11)
            "600, Open,      700, true"   // Path 5 (1 -> 2 -> 4 -> 6 -> 8 -> 10 -> 11)
    })
    public void test_path_TransactionProcessor(double amount, String status, int creditScore, boolean expectedResult) {

        boolean result = TransactionProcessor.validateTransactionMetrics(
                amount, 500, status, creditScore);

        assertEquals(expectedResult, result);
    }

}
