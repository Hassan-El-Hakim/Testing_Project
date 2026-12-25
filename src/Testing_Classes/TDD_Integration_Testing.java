package Testing_Classes;

import Classes.Account;
import Classes.AccountService;
import Classes.ClientController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TDD_Integration_Testing {
    private static final String DENIED = "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private Account source;
    private Account target;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        source = new Account("ACC-1001", 1000, "Verified");
        target = new Account("ACC-1002", 0, "Verified");
        AccountService service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);
        controller = new ClientController(service);
    }

    // CS13
    @Test
    void testWithdrawGoodScore() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 800, 700));
        assertEquals(200, source.getBalance());
    }

    // CS14
    @Test
    void testWithdrawLowScore() {
        assertEquals(DENIED, controller.handleWithdrawal("ACC-1001", 800, 599));
        assertEquals(1000, source.getBalance());
    }

    // CS15
    @Test
    void testWithdrawSmallAmount() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 500, 599));
        assertEquals(500, source.getBalance());
    }

    // CS16
    @Test
    void testTransferGoodScore() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 800, 700));
        assertEquals(200, source.getBalance());
        assertEquals(800, target.getBalance());
    }

    // CS17
    @Test
    void testTransferLowScore() {
        assertEquals(DENIED, controller.handleTransfer("ACC-1001", "ACC-1002", 800, 599));
        assertEquals(1000, source.getBalance());
        assertEquals(0, target.getBalance());
    }

    // CS18
    @Test
    void testTransferBadScore() {
        assertThrows(IllegalArgumentException.class, () -> controller.handleTransfer("ACC-1001", "ACC-1002", 100, 299));
        assertEquals(1000, source.getBalance());
        assertEquals(0, target.getBalance());
    }

    // CS19
    @Test
    void testTransferSuspended() {
        source.setStatus("Suspended");
        assertEquals("Transfer failed: Account is not verified", controller.handleTransfer("ACC-1001", "ACC-1002", 100, 700));
        assertEquals(1000, source.getBalance());
        assertEquals(0, target.getBalance());
    }

    // CS20
    @Test
    void testWithdrawUnverified() {
        source.setStatus("Unverified");
        assertEquals("Withdrawal failed: Account is not verified", controller.handleWithdrawal("ACC-1001", 100, 700));
        assertEquals(1000, source.getBalance());
    }

    // CS21
    @Test
    void testLoanGoodScore() {
        assertEquals("Loan approved", controller.handleLoanRequest("ACC-1001", 800, 700));
    }

    // CS22
    @Test
    void testLoanLowScore() {
        assertEquals(DENIED, controller.handleLoanRequest("ACC-1001", 800, 599));
    }

    // CS23
    @Test
    void testLoanBadScore() {
        assertThrows(IllegalArgumentException.class, () -> controller.handleLoanRequest("ACC-1001", 800, 851));
    }

    // CS24
    @Test
    void testLoanSuspended() {
        source.setStatus("Suspended");
        assertEquals("Loan failed: Account is not verified", controller.handleLoanRequest("ACC-1001", 800, 700));
    }

    // CS25
    @Test
    void testLoanZeroAmount() {
        assertEquals("Loan failed: Invalid account or amount", controller.handleLoanRequest("ACC-1001", 0, 700));
    }
}
