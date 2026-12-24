package Classes;

public class LoginService {

    public static final String ERR_ID_BLANK  = "Client ID cannot be blank.";
    public static final String ERR_ID_FORMAT = "Invalid format. Expected format: ACC-XXXX.";
    public static final String ERR_PW_SHORT  = "Password must be at least 4 characters long.";
    public static final String ERR_PW_LONG   = "Password cannot exceed 8 characters.";
    public static final String ERR_PW_CHARS  = "Password must contain alphanumeric characters only.";
    public static final String ERR_ROLE      = "Please select a user role.";

    /** @return null if valid, otherwise the error message. */
    public static String validateClientId(String id) {
        if (id == null || id.trim().isEmpty()) return ERR_ID_BLANK;
        return id.matches("ACC-[0-9]{4}") ? null : ERR_ID_FORMAT;
    }

    /** @return null if valid, otherwise the error message. */
    public static String validatePassword(String pw) {
        if (pw == null || pw.length() < 4) return ERR_PW_SHORT;
        if (pw.length() > 8) return ERR_PW_LONG;
        return pw.matches("[A-Za-z0-9]+") ? null : ERR_PW_CHARS;
    }

    /** @return null if valid, otherwise the error message. */
    public static String validateRole(String role) {
        if ("Client".equals(role) || "Administrator".equals(role)) return null;
        return ERR_ROLE;
    }

    /** @return the dashboard the role is routed to, or null if the role is invalid. */
    public static String route(String role) {
        if ("Client".equals(role)) return "ClientDashboard";
        if ("Administrator".equals(role)) return "AdminDashboard";
        return null;
    }
    public static String login(String accountNumber,String password, Double balance,String role, String status){
        if (validateClientId(accountNumber)!=null) return validateClientId(accountNumber);
        if (validatePassword(password)!=null) return validatePassword(password);
        if (validateRole(role)!=null) return validateRole(role);
        return "Login Successful!";
    }
}
