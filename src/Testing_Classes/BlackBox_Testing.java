package Testing_Classes;

import Classes.Account;
import Classes.AccountService;
import Classes.ClientController;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-box tests for Account (JUnit 5): one parameterized test per method.
 */
class AccountBlackBoxTest {

    private static final double DELTA = 0.0001;

    // ------------------------------------------------------------------
    // deposit(amount)
    // columns: status, initialBalance, amount, expectedResult, expectedBalance
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "deposit: status={0}, balance={1}, amount={2} -> expectedBool={3}, expectedBalance={4}")
    @CsvSource({
            "Verified,   100, 50,       true,  150",     // normal valid deposit
            "Verified,   100, 0.01,     true,  100.01",  // smallest valid amount (boundary)
            "Verified,   100, 0,        false, 100",     // zero amount (boundary)
            "Verified,   100, -0.01,    false, 100",     // just below zero (boundary)
            "Verified,   100, -50,      false, 100",     // negative amount
            "Suspended,  100, 50,       false, 100",     // suspended account: view-only(Defect)
            "Closed,     100, 50,       false, 100",     // closed account is blocked
            "Unverified, 0,   50,       false, 0"        // unverified: no deposits permitted(Defect)
    })
    void deposit(String status, double initialBalance, double amount,
                 boolean expectedBool, double expectedBalance) {

        Account account = new Account("ACC-0010", initialBalance, status);

        assertEquals(expectedBool, account.deposit(amount));
        assertEquals(expectedBalance, account.getBalance(), DELTA);
    }

    // ------------------------------------------------------------------
    // withdraw(amount)
    // columns: status, initialBalance, amount, expectedResult, expectedBalance
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "withdraw: status={0}, balance={1}, amount={2} -> expectedBool={3}, expectedBalance={4}")
    @CsvSource({
            "Verified,   500, 100,      true,  400",     // normal valid withdrawal
            "Verified,   500, 0.01,     true,  499.99",  // smallest valid amount (boundary) based on balance being 500
            "Verified,   500, 499.99,   true,  0.01",    // just below the balance (boundary) based on balance being 500
            "Verified,   500, 500,      true,  0",       // exactly the balance (boundary) based on balance being 500
            "Verified,   500, 500.01,   false, 500",     // just above the balance (boundary) based on balance being 500
            "Verified,   500, 0,        false, 500",     // zero amount (boundary)
            "Verified,   500, -10,      false, 500",     // negative amount
            "Suspended,  500, 100,      false, 500",     // suspended: withdrawal locked
            "Closed,     500, 100,      false, 500",     // closed account is blocked
            "Unverified, 500, 100,      false, 500"      // unverified: no withdrawals permitted(Defect)
    })
    void withdraw(String status, double initialBalance, double amount, boolean expectedBool, double expectedBalance) {

        Account account = new Account("ACC-0010", initialBalance, status);

        assertEquals(expectedBool, account.withdraw(amount));
        assertEquals(expectedBalance, account.getBalance(), DELTA);
    }

    // ------------------------------------------------------------------
    // transfer(target, amount, limit)
    // columns: sourceStatus, sourceBalance, targetStatus, amount, limit,
    //          expectedResult, expectedSourceBalance, expectedTargetBalance
    // targetStatus NULL means "pass null as the target account"
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "Transfer: sourceStatus={0}, sourceBalance={1}, targetStatus={2}, amount={3}, limit={4} -> expectedResult={5}")
    @CsvSource({
            "Verified,   5000, Verified,   50,      1000, true,  4950,    50",     // normal valid transfer
            "Verified,   5000, Verified,   0.01,    1000, true,  4999.99, 0.01",   // smallest valid amount (boundary)
            "Verified,   5000, Verified,   999.99,  1000, true,  4000.01, 999.99", // just below the limit (boundary)
            "Verified,   5000, Verified,   1000,    1000, true,  4000,    1000",   // exactly the limit (boundary)
            "Verified,   5000, Verified,   1000.01, 1000, false, 5000,    0",      // just over the limit (boundary)
            "Verified,   5000, Verified,   0,       1000, false, 5000,    0",      // zero amount (boundary)
            "Verified,   5000, Verified,   -1,      1000, false, 5000,    0",      // negative amount
            "Verified,   500,  Verified,   500,     1000, true,  0,       500",    // exactly the balance (boundary)
            "Verified,   500,  Verified,   500.01,  1000, false, 500,     0",      // more than the balance (boundary)
            "Suspended,  5000, Verified,   100,     1000, false, 5000,    0",      // suspended source: transfer locked
            "Closed,     5000, Verified,   100,     1000, false, 5000,    0",      // closed source is blocked
            "Unverified, 5000, Verified,   100,     1000, false, 5000,    0",      // unverified: no transfers permitted
            "Verified,   5000, Suspended,  100,     1000, true,  4900,    100",    // suspended target can receive money
            "Verified,   5000, Closed,     100,     1000, false, 5000,    0",      // closed target rejected
            "Verified,   5000, NULL,       100,     1000, false, 5000,    0"       // null target rejected
    })
    void transfer(String sourceStatus, double sourceBalance, String targetStatus, double amount, double limit, boolean expectedResult, double expectedSourceBalance, double expectedTargetBalance) {

        Account source = new Account("ACC-1001", sourceBalance, sourceStatus);
        Account target = targetStatus.equals("NULL") ? null : new Account("ACC-1002", 0, targetStatus);

        assertEquals(expectedResult, source.transfer(target, amount, limit));
        assertEquals(expectedSourceBalance, source.getBalance(), DELTA);

        if (target != null) {
            assertEquals(expectedTargetBalance, target.getBalance(), DELTA);
        }
    }


    @ParameterizedTest(name = "dailytransfer: firsttrans{0}, secondtrans {1} -> excpectedReslut{2}")
    @CsvSource({
            "600, 400, true", // Total = $1,000: exactly at the daily limit, so the second transfer should succeed.
            "600, 400.01, false", // Total = $1,000.01: exceeds the daily limit, so the second transfer should fail.(Defect)
            "500, 500, true", // Total = $1,000: exactly at the daily limit, so the second transfer should succeed.
            "1000, 0.01, false" // Total = $1,000.01: exceeds the daily limit, so the second transfer should fail.(Defect)
    })
    void dailyTransferLimitTest(double firstTransfer, double secondTransfer, boolean expectedSecondTransfer) {

        AccountService service = new AccountService();

        Account source = new Account("SRC", 5000, "Verified");
        Account target = new Account("TGT", 0, "Verified");

        service.addAccount(source);
        service.addAccount(target);

        ClientController controller = new ClientController(service);

        // First transfer
        String firstResult = controller.handleTransfer("SRC", "TGT", firstTransfer);

        assertEquals("Transfer successful", firstResult);

        // Second transfer: test the cumulative daily limit
        String secondResult = controller.handleTransfer("SRC", "TGT", secondTransfer);

        if (expectedSecondTransfer) {
            assertEquals("Transfer successful", secondResult);
        } else {
            assertEquals(
                    "Transfer failed: Check status, balance, or transfer limit ($1,000.0)", secondResult
            );
        }
    }


}