package Testing_Classes;

import Classes.Account;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Mutation testing suite for Account.deposit() and Account.withdraw().
 * All tests must pass on the original Account; a mutant is killed when at least one fails.
 */
class MutationTest {

    private static final double DELTA = 0.0001;

    private Account account(String status) {
        return new Account("ACC-1001", 100, status);
    }

    // ---------------- deposit ----------------

    @Test
    void TC01_validDeposit() {
        Account acc = account("Verified");
        assertTrue(acc.deposit(50));
        assertEquals(150, acc.getBalance(), DELTA);
    }

    @Test
    void TC02_zeroDeposit() {
        Account acc = account("Verified");
        assertFalse(acc.deposit(0));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC03_negativeDeposit() {
        Account acc = account("Verified");
        assertFalse(acc.deposit(-50));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC04_depositToClosedAccount() {
        Account acc = account("Closed");
        assertFalse(acc.deposit(50));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    // ---------------- withdraw ----------------

    @Test
    void TC05_validWithdrawal() {
        Account acc = account("Verified");
        assertTrue(acc.withdraw(40));
        assertEquals(60, acc.getBalance(), DELTA);
    }

    @Test
    void TC06_withdrawalGreaterThanBalance() {
        Account acc = account("Verified");
        assertFalse(acc.withdraw(150));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC07_withdrawalEqualToBalance() {
        Account acc = account("Verified");
        assertTrue(acc.withdraw(100));
        assertEquals(0, acc.getBalance(), DELTA);
    }

    @Test
    void TC08_withdrawalFromSuspendedAccount() {
        Account acc = account("Suspended");
        assertFalse(acc.withdraw(50));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC09_withdrawalFromClosedAccount() {
        Account acc = account("Closed");
        assertFalse(acc.withdraw(50));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC10_zeroWithdrawal() {
        Account acc = account("Verified");
        assertFalse(acc.withdraw(0));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC11_negativeWithdrawal() {
        Account acc = account("Verified");
        assertFalse(acc.withdraw(-50));
        assertEquals(100, acc.getBalance(), DELTA);
    }

    @Test
    void TC12_withdrawalJustAboveBalance() {
        Account acc = account("Verified");
        assertFalse(acc.withdraw(100.01));
        assertEquals(100, acc.getBalance(), DELTA);
    }
}
