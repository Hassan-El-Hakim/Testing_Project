package Testing_Classes;

import Classes.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Mutation_Testing {
    @Test
    void testDeposit() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertTrue(acc.deposit(50));
        assertEquals(150, acc.getBalance());
    }

    @Test
    void testDepositZero() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.deposit(0));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testDepositNegative() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.deposit(-50));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testDepositClosed() {
        Account acc = new Account("ACC-1001", 100, "Closed");
        assertFalse(acc.deposit(50));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdraw() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertTrue(acc.withdraw(40));
        assertEquals(60, acc.getBalance());
    }

    @Test
    void testWithdrawTooMuch() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.withdraw(150));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdrawAll() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertTrue(acc.withdraw(100));
        assertEquals(0, acc.getBalance());
    }

    @Test
    void testWithdrawSuspended() {
        Account acc = new Account("ACC-1001", 100, "Suspended");
        assertFalse(acc.withdraw(50));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdrawClosed() {
        Account acc = new Account("ACC-1001", 100, "Closed");
        assertFalse(acc.withdraw(50));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdrawZero() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.withdraw(0));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdrawNegative() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.withdraw(-50));
        assertEquals(100, acc.getBalance());
    }

    @Test
    void testWithdrawJustOver() {
        Account acc = new Account("ACC-1001", 100, "Verified");
        assertFalse(acc.withdraw(100.01));
        assertEquals(100, acc.getBalance());
    }
}
