package Classes;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller class coordinating user actions (GUI requests) with services.
 */
public class ClientController {
    private AccountService accountService;
    private double dailyTransferLimit = 1000.0; // Defined limit rule
    private CreditScoreCheck creditScoreCheck = new CreditScoreCheck();

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String handleDeposit(String accountNumber, double amount) {
        boolean success = accountService.processDeposit(accountNumber, amount);
        if (success) {
            return "Deposit successful";
        } else {
            return "Deposit failed: Invalid amount or account closed";
        }
    }

    public String handleWithdrawal(String accountNumber, double amount) {
        boolean success = accountService.processWithdrawal(accountNumber, amount);
        if (success) {
            return "Withdrawal successful";
        } else {
            return "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
        }
    }

    public String handleTransfer(String sourceAccNo, String targetAccNo, double amount) {
        Account source = accountService.findAccount(sourceAccNo);
        Account target = accountService.findAccount(targetAccNo);

        if (source == null || target == null) {
            return "Transfer failed: Account not found";
        }

        boolean success = source.transfer(target, amount, dailyTransferLimit);
        if (success) {
            return "Transfer successful";
        } else {
            return "Transfer failed: Check status, balance, or transfer limit ($" + dailyTransferLimit + ")";
        }
    }

    // Same as handleWithdrawal, but the credit score is checked first
    public String handleWithdrawal(String accountNumber, double amount, int creditScore) {
        Account account = accountService.findAccount(accountNumber);
        if (account != null && !creditScoreCheck.check(creditScore, amount, account.getStatus())) {
            if (creditScoreCheck.getMessage().isEmpty()) {
                return "Withdrawal failed: Account is not verified";
            }
            return creditScoreCheck.getMessage();
        }
        return handleWithdrawal(accountNumber, amount);
    }

    // Same as handleTransfer, but the credit score is checked first
    public String handleTransfer(String sourceAccNo, String targetAccNo, double amount, int creditScore) {
        Account source = accountService.findAccount(sourceAccNo);
        if (source != null && !creditScoreCheck.check(creditScore, amount, source.getStatus())) {
            if (creditScoreCheck.getMessage().isEmpty()) {
                return "Transfer failed: Account is not verified";
            }
            return creditScoreCheck.getMessage();
        }
        return handleTransfer(sourceAccNo, targetAccNo, amount);
    }

    // Only approves or rejects the loan, it does not add money
    public String handleLoanRequest(String accountNumber, double amount, int creditScore) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null || amount <= 0) {
            return "Loan failed: Invalid account or amount";
        }
        if (!creditScoreCheck.check(creditScore, amount, account.getStatus())) {
            if (creditScoreCheck.getMessage().isEmpty()) {
                return "Loan failed: Account is not verified";
            }
            return creditScoreCheck.getMessage();
        }
        return "Loan approved";
    }
}
