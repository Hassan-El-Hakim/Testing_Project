
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import Classes.Account;

public class StateTest {
    Classes.Account account;

    @BeforeEach
    void setup(){
        account = new Account("ACC001", 0.0, "Unverified");
    }

    @Test
    void stateCoverage(){
        assertEquals("Unverified", account.getStatus());

        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());

        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void eventCoverage(){
        assertEquals("Unverified", account.getStatus());

        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }

    @Test
    void transitionCoverage(){
        // Check unverified 1. adminreject/timeout
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());

        // 2.admin Verfiy then closed
        setup();
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());

        // register a new account 3.
        setup();
        assertEquals("Unverified", account.getStatus());

        // admin verify: unverified to verified
        account.updateStatus("Verify");
        assertEquals("Verified", account.getStatus());
        // violation: verified to suspended
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        // appeal: suspended to verified
        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
        // violation: verified to suspended
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        // admin close: suspended to closed
        account.updateStatus("AdminAction");
        assertEquals("Closed", account.getStatus());
    }
}
