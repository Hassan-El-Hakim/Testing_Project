package Classes;

public class CreditScoreCheck {
    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int GOOD_SCORE = 600;
    private static final double HIGH_VALUE = 500;

    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
        message = "";
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        if (creditScore < GOOD_SCORE && amount > HIGH_VALUE) {
            message = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }
        return true;
    }

    public String getMessage() {
        return message;
    }
}
