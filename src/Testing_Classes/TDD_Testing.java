package Testing_Classes;

import Classes.CreditScoreCheck;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TDD_Testing {
    // CS01
    @Test
    void testBestScore() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertTrue(c.check(850, 1000, "Verified"));
    }

    // CS02
    @Test
    void testLowestGoodScore() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertTrue(c.check(600, 500.01, "Verified"));
    }

    // CS03
    @Test
    void testLowScoreHighAmount() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertFalse(c.check(599, 500.01, "Verified"));
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.", c.getMessage());
    }

    // CS04
    @Test
    void testLowScoreSmallAmount() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertTrue(c.check(599, 500, "Verified"));
    }

    // CS05
    @Test
    void testLowestValidScore() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertTrue(c.check(300, 100, "Verified"));
    }

    // CS06
    @Test
    void testScoreTooLow() {
        CreditScoreCheck c = new CreditScoreCheck();
        Exception e = assertThrows(IllegalArgumentException.class, () -> c.check(299, 100, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", e.getMessage());
    }

    // CS07
    @Test
    void testScoreTooHigh() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertThrows(IllegalArgumentException.class, () -> c.check(851, 100, "Verified"));
    }

    // CS08
    @Test
    void testSuspended() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertFalse(c.check(700, 100, "Suspended"));
    }

    // CS09
    @Test
    void testClosed() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertFalse(c.check(700, 100, "Closed"));
    }

    // CS10
    @Test
    void testUnverified() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertFalse(c.check(700, 100, "Unverified"));
    }

    // CS11
    @Test
    void testSuspendedBadScore() {
        CreditScoreCheck c = new CreditScoreCheck();
        assertFalse(c.check(200, 100, "Suspended"));
    }

    // CS12
    @Test
    void testMessageCleared() {
        CreditScoreCheck c = new CreditScoreCheck();
        c.check(599, 1000, "Verified");
        assertTrue(c.check(700, 1000, "Verified"));
        assertEquals("", c.getMessage());
    }
}
