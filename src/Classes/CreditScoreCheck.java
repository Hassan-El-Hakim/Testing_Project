package Classes;

// Iteration 1: empty class
// Result: the tests do not compile
/*
public class CreditScoreCheck {
}
*/

// Iteration 2: stub, only the function name
// Result: 0 passed, 12 failed
/*
public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("Not written yet");
    }

    public String getMessage() {
        return message;
    }
}
*/

// Iteration 3: status rule
// Result: 4 passed, 8 failed
/*
public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        throw new UnsupportedOperationException("Not written yet");
    }

    public String getMessage() {
        return message;
    }
}
*/

// Iteration 4: score range rule
// Result: 6 passed, 6 failed
/*
public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
        if (!accountStatus.equals("Verified")) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        throw new UnsupportedOperationException("Not written yet");
    }

    public String getMessage() {
        return message;
    }
}
*/

// Iteration 5: low score with a high amount
// Result: 7 passed, 5 failed
/*
public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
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
        throw new UnsupportedOperationException("Not written yet");
    }

    public String getMessage() {
        return message;
    }
}
*/

// Iteration 6: approve everything else
// Result: 11 passed, 1 failed
/*
public class CreditScoreCheck {
    private String message = "";

    public boolean check(int creditScore, double amount, String accountStatus) {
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
*/

// Iteration 7: clear the old message
// Result: 12 passed
/*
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
*/

// Iteration 8: refactoring, the numbers have names (final code)
// Result: 12 passed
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
