package Testing_Classes;

import Classes.Account;
import Classes.AccountService;
import Classes.ClientController;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AccountIntegrationTest {

    // ==========================================
    // STAGE 1: TOP-DOWN INTEGRATION
    // Real ClientController + Stub AccountService
    // ==========================================

    @Test
    void stage1_controllerWithStubService() {

        // Create a fake AccountService (Stub)
        StubAccountService stubService = new StubAccountService();

        // Connect the real Controller to the Stub Service
        ClientController controller =
                new ClientController(stubService);

        // Test successful deposit response
        stubService.depositResult = true;

        assertEquals(
                "Deposit successful",
                controller.handleDeposit("A1", 100)
        );

        // Test failed deposit response
        stubService.depositResult = false;

        assertEquals(
                "Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("A1", -10)
        );

        // Test successful withdrawal response
        stubService.withdrawalResult = true;

        assertEquals(
                "Withdrawal successful",
                controller.handleWithdrawal("A1", 50)
        );

        // Test failed withdrawal response
        stubService.withdrawalResult = false;

        assertEquals(
                "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("A1", 1000)
        );
    }


    // ==========================================
    // STAGE 2: TOP-DOWN INTEGRATION
    // Real ClientController + Real AccountService
    // + Stub Account
    // ==========================================

    @Test
    void stage2_controllerAndServiceWithStubAccount() {

        // Create the real AccountService
        AccountService service = new AccountService();

        // Create a fake Account (Stub)
        StubAccount stubAccount =
                new StubAccount("A1", 500, "Verified");

        // Register the Stub Account inside the real Service
        service.addAccount(stubAccount);

        // Connect the real Controller to the real Service
        ClientController controller =
                new ClientController(service);

        // Test deposit through Controller and Service
        assertEquals(
                "Deposit successful",
                controller.handleDeposit("A1", 100)
        );

        // Verify that the Service called the Account's deposit method
        assertTrue(stubAccount.depositCalled);

        // Test withdrawal through Controller and Service
        assertEquals(
                "Withdrawal successful",
                controller.handleWithdrawal("A1", 50)
        );

        // Verify that the Service called the Account's withdrawal method
        assertTrue(stubAccount.withdrawCalled);

        // Test deposit when the account does not exist
        assertEquals(
                "Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("UNKNOWN", 100)
        );

        // Test withdrawal when the account does not exist
        assertEquals(
                "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("UNKNOWN", 50)
        );
    }


    // ==========================================
    // STAGE 3: COMPLETE INTEGRATION
    // Real ClientController + Real AccountService
    // + Real Account
    // ==========================================

    @Test
    void stage3_completeIntegration() {

        // Create the real AccountService
        AccountService service = new AccountService();

        // Create two real bank accounts
        Account source =
                new Account("A1", 500, "Verified");

        Account target =
                new Account("A2", 50, "Verified");

        // Register both accounts in the Service
        service.addAccount(source);
        service.addAccount(target);

        // Connect the real Controller to the real Service
        ClientController controller =
                new ClientController(service);

        // --------------------------------------
        // Test Deposit
        // --------------------------------------

        assertEquals(
                "Deposit successful",
                controller.handleDeposit("A1", 100)
        );

        // Initial balance: 500
        // Deposit: 100
        // Expected balance: 600
        assertEquals(600, source.getBalance(), 0.0001);


        // --------------------------------------
        // Test Withdrawal
        // --------------------------------------

        assertEquals(
                "Withdrawal successful",
                controller.handleWithdrawal("A1", 50)
        );

        // Previous balance: 600
        // Withdrawal: 50
        // Expected balance: 550
        assertEquals(550, source.getBalance(), 0.0001);


        // --------------------------------------
        // Test Transfer
        // --------------------------------------

        assertEquals(
                "Transfer successful",
                controller.handleTransfer("A1", "A2", 200)
        );

        // Source balance: 550 - 200 = 350
        // Target balance: 50 + 200 = 250

        assertEquals(350, source.getBalance(), 0.0001);
        assertEquals(250, target.getBalance(), 0.0001);
    }


    // ==========================================
    // STAGE 3: INTEGRATION FAILURE HANDLING
    // Verify that failed operations do not change
    // either account's balance.
    // ==========================================

    @Test
    void stage3_failedOperationsDoNotChangeBalances() {

        // Create the real AccountService
        AccountService service = new AccountService();

        // Create two real bank accounts
        Account source =
                new Account("A1", 100, "Verified");

        Account target =
                new Account("A2", 50, "Verified");

        // Register both accounts
        service.addAccount(source);
        service.addAccount(target);

        // Connect Controller to Service
        ClientController controller =
                new ClientController(service);

        // --------------------------------------
        // Test Invalid Deposit
        // --------------------------------------

        assertEquals(
                "Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("A1", -20)
        );


        // --------------------------------------
        // Test Withdrawal with Insufficient Funds
        // --------------------------------------

        assertEquals(
                "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("A1", 200)
        );


        // --------------------------------------
        // Test Transfer with Insufficient Funds
        // --------------------------------------

        assertEquals(
                "Transfer failed: Check status, balance, or transfer limit ($1000.0)",
                controller.handleTransfer("A1", "A2", 200)
        );


        // --------------------------------------
        // Verify that balances remain unchanged
        // --------------------------------------

        assertEquals(100, source.getBalance(), 0.0001);
        assertEquals(50, target.getBalance(), 0.0001);
    }


    // ==========================================
    // STUB CLASSES
    // ==========================================

    // Stub AccountService:
    // Used in Stage 1 to simulate service responses
    // without depending on the real AccountService.

    static class StubAccountService extends AccountService {

        boolean depositResult;
        boolean withdrawalResult;

        @Override
        public boolean processDeposit(
                String accountNumber, double amount) {

            return depositResult;
        }

        @Override
        public boolean processWithdrawal(
                String accountNumber, double amount) {

            return withdrawalResult;
        }
    }


    // Stub Account:
    // Used in Stage 2 to simulate Account operations
    // and verify whether the Service calls them.

    static class StubAccount extends Account {

        boolean depositCalled = false;
        boolean withdrawCalled = false;

        StubAccount(String accountNumber, double balance, String status) {
            super(accountNumber, balance, status);
        }

        @Override
        public boolean deposit(double amount) {
            depositCalled = true;
            return true;
        }

        @Override
        public boolean withdraw(double amount) {
            withdrawCalled = true;
            return true;
        }
    }
}