package Testing_Classes;
import Classes.Account;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-box tests for Account (JUnit 5): one parameterized test per method.
 * Rows tagged [SPEC GAP] follow the requirements document and are expected
 * to FAIL against the current code (those failures are the defects to report).
 */
class AccountBlackBoxTest {

    private static final double DELTA = 0.0001;
    // ------------------------------------------------------------------
    // deposit(amount)
    // columns: status, initialBalance, amount, expectedResult, expectedBalance
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "deposit: status{0}, balance {1}, amount {2} -> expectedBool{3}, expectedBalance {4}")
    @CsvSource({
            "Verified,   100, 50,       true,  150",     // normal valid deposit
            "Verified,   100, 0.01,     true,  100.01",  // smallest valid amount (boundary)
            "Verified,   100, 0,        false, 100",     // zero amount (boundary)
            "Verified,   100, -0.01,    false, 100",     // just below zero (boundary)
            "Verified,   100, -50,      false, 100",     // negative amount
            "Suspended,  100, 50,       true,  150",     // suspended can still deposit (view-only for withdraw/transfer)
            "Closed,     100, 50,       false, 100",     // closed account is blocked
            "Unverified, 0,   50,       false, 0",       // [SPEC GAP] unverified: no deposits permitted
            "Verified,   100, NaN,      false, 100"     // [SPEC GAP] non-numeric value must be rejected
    })
    void deposit(String status, double initialBalance, double amount, boolean expectedBool, double expectedBalance) {
        Account account = new Account("ACC-0010", initialBalance, status);

        assertEquals(expectedBool, account.deposit(amount));
        assertEquals(expectedBalance, account.getBalance(), DELTA);
    }

    // ------------------------------------------------------------------
    // withdraw(amount)
    // columns: status, initialBalance, amount, expectedResult, expectedBalance
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "withdraw: status{0}, balance {1}, amount {2} -> expectedBool{3}, expectedBalance {4}")
    @CsvSource({
            "Verified,   500, 100,      true,  400",     // normal valid withdrawal
            "Verified,   500, 0.01,     true,  499.99",  // smallest valid amount (boundary)
            "Verified,   500, 499.99,   true,  0.01",    // just below the balance (boundary)
            "Verified,   500, 500,      true,  0",       // exactly the balance (boundary)
            "Verified,   500, 500.01,   false, 500",     // just above the balance (boundary)
            "Verified,   500, 0,        false, 500",     // zero amount (boundary)
            "Verified,   500, -10,      false, 500",     // negative amount
            "Suspended,  500, 100,      false, 500",     // suspended: withdraw locked
            "Closed,     500, 100,      false, 500",     // closed account is blocked
            "Unverified, 500, 100,      false, 500",     // [SPEC GAP] unverified: no withdrawals permitted
            "Verified,   500, NaN,      false, 500",     // [SPEC GAP] non-numeric value must be rejected
    })
    void withdraw(String status, double initialBalance, double amount, boolean expectedBool, double expectedBalance) {
        Account account = new Account("ACC-0010", initialBalance, status);

        assertEquals(expectedBool, account.withdraw(amount));
        assertEquals(expectedBalance, account.getBalance(), DELTA);
    }

    // ------------------------------------------------------------------
    // transfer(target, amount, limit)   (target starts with balance 0)
    // columns: sourceStatus, sourceBalance, targetStatus, amount, limit,
    //          expectedResult, expectedSourceBalance, expectedTargetBalance
    // targetStatus NULL means "pass null as the target account"
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "transfer: {0} bal {1} -> {2}, amount {3}, limit {4} -> {5}")
    @CsvSource({
            "Verified,   5000, Verified, 50,      1000, true,  4950,    50",     // normal valid transfer
            "Verified,   5000, Verified, 0.01,    1000, true,  4999.99, 0.01",   // smallest valid amount (boundary)
            "Verified,   5000, Verified, 999.99,  1000, true,  4000.01, 999.99", // just below the limit (boundary)
            "Verified,   5000, Verified, 1000,    1000, true,  4000,    1000",   // exactly the limit (boundary)
            "Verified,   5000, Verified, 1000.01, 1000, false, 5000,    0",      // just over the limit (boundary)
            "Verified,   5000, Verified, 0,       1000, false, 5000,    0",      // zero amount (boundary)
            "Verified,   5000, Verified, -1,      1000, false, 5000,    0",      // negative amount
            "Verified,   500,  Verified, 500,     1000, true,  0,       500",    // exactly the balance (boundary)
            "Verified,   500,  Verified, 500.01,  1000, false, 500,     0",      // more than the balance (boundary)
            "Suspended,  5000, Verified, 100,     1000, false, 5000,    0",      // suspended source: transfer locked
            "Closed,     5000, Verified, 100,     1000, false, 5000,    0",      // closed source is blocked
            "Unverified, 5000, Verified, 100,     1000, false, 5000,    0",      // [SPEC GAP] unverified: no transfers
            "Verified,   5000, Closed,   100,     1000, false, 5000,    0",      // closed target: nothing moves, no money lost
            "Verified,   5000, NULL,     100,     1000, false, 5000,    0",      // null target rejected
            "Verified,   5000, Verified, NaN,     1000, false, 5000,    0"       // [SPEC GAP] non-numeric value must be rejected
    })
    void transfer(String sourceStatus, double sourceBalance, String targetStatus,
                  double amount, double limit, boolean expectedResult,
                  double expectedSourceBalance, double expectedTargetBalance) {
        Account source = new Account("ACC-1001", sourceBalance, sourceStatus);
        Account target = targetStatus.equals("NULL") ? null : new Account("ACC-1002", 0, targetStatus);

        assertEquals(expectedResult, source.transfer(target, amount, limit));
        assertEquals(expectedSourceBalance, source.getBalance());
        if (target != null) {
            assertEquals(expectedTargetBalance, target.getBalance(), DELTA);
        }
    }

    // ------------------------------------------------------------------
    // updateStatus(trigger)
    // columns: initialStatus, trigger, expectedStatus
    // (the code's trigger names: Verify, Violation, AdminAction, Appeal)
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "updateStatus: {0} + {1} -> {2}")
    @CsvSource(value = {
            "Unverified, Verify,      Verified",    // valid: KYC verified by admin
            "Unverified, AdminAction, Closed",      // valid: admin rejects / closes
            "Unverified, Violation,   Unverified",  // illegal: no change
            "Unverified, Appeal,      Unverified",  // illegal: no change
            "Verified,   Violation,   Suspended",   // valid: fraud / suspicious activity
            "Verified,   AdminAction, Closed",      // valid: admin closes
            "Verified,   Verify,      Verified",    // illegal: already verified, no change
            "Verified,   Appeal,      Verified",    // illegal: nothing to appeal, no change
            "Suspended,  Appeal,      Verified",    // valid: appeal accepted
            "Suspended,  AdminAction, Closed",      // valid: permanent ban
            "Suspended,  Verify,      Suspended",   // illegal: no change
            "Suspended,  Violation,   Suspended",   // illegal: already suspended, no change
            "Closed,     Verify,      Closed",      // terminal state: no change
            "Closed,     Violation,   Closed",      // terminal state: no change
            "Closed,     Appeal,      Closed",      // terminal state: appeal on closed must be blocked
            "Closed,     AdminAction, Closed",      // terminal state: stays closed
            "Verified,   Foo,         Verified",    // unknown trigger: no change
            "Verified,   verify,      Verified",    // wrong case: no change
            "Verified,   '',          Verified",    // empty trigger: no change
            "Verified,   NULL,        Verified"     // [SPEC GAP] null trigger must not crash
    }, nullValues = "NULL")
    void updateStatus(String initialStatus, String trigger, String expectedStatus) {
        Account account = new Account("ACC-1001", 100, initialStatus);

        assertDoesNotThrow(() -> account.updateStatus(trigger));
        assertEquals(expectedStatus, account.getStatus());
    }

    // ------------------------------------------------------------------
    // constructor, getters and setStatus
    // columns: accountNumber, balance, status, newStatus
    // ------------------------------------------------------------------
    @ParameterizedTest(name = "getters/setStatus: {0}, {1}, {2} -> {3}")
    @CsvSource({
            "ACC-1001, 250.75, Verified,   Suspended",  // typical account, status changed
            "ACC-0000, 0,      Unverified, Verified",   // zero balance, new account
            "ACC-9999, 1000000, Closed,    Closed"      // large balance, same status set again
    })
    void gettersAndSetStatus(String accountNumber, double balance, String status, String newStatus) {
        Account account = new Account(accountNumber, balance, status);

        assertEquals(accountNumber, account.getAccountNumber());
        assertEquals(balance, account.getBalance(), DELTA);
        assertEquals(status, account.getStatus());

        account.setStatus(newStatus);
        assertEquals(newStatus, account.getStatus());
    }
}