package Classes;

public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
        message = "";
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        if (creditScore < 600 && amount > 500) {
            message = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }
        return true;
    }

    public String getMessage() {
        return message;
    }
}
