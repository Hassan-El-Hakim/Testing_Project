
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Duration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class GuiTest {

    static final String INVALID_FORMAT = "Invalid format. Expected format: ACC-XXXX.";
    static final String TARGET_NOT_FOUND = "Target account not found or not available.";
    static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }

    @AfterEach
    void closeBrowser() {
        driver.quit();
    }

    // Helpers

    void open(String page) {
        driver.get(Path.of(page).toAbsolutePath().toUri().toString());
    }

    WebElement find(String id) {
        return driver.findElement(By.id(id));
    }

    String text(String id) {
        return find(id).getText();
    }

    void click(String id) {
        find(id).click();
    }

    void type(String id, String value) {
        find(id).clear();
        find(id).sendKeys(value);
    }

    void waitForPage(String page) {
        wait.until(ExpectedConditions.urlContains(page));
    }

    void login(String clientId, String pin, String role) {
        open("login.html");
        type("clientId", clientId);
        type("password", pin);
        if (role.equals("Client")) click("roleClient");
        if (role.equals("Administrator")) click("roleAdmin");
        click("loginBtn");
    }

    void loginAsClient(String clientId, String pin) {
        login(clientId, pin, "Client");
        waitForPage("dashboard.html");
    }

    void loginAsAlice() {
        loginAsClient("ACC-1001", "1234");
    }

    void loginAsAdmin() {
        login("ACC-9000", "admin123", "Administrator");
        waitForPage("admin.html");
    }

    void checkLoginError(String clientId, String pin, String role, String error) {
        login(clientId, pin, role);
        assertEquals(error, text("error"));
        assertTrue(driver.getCurrentUrl().contains("login.html"));
    }

    void deposit(String amount) {
        type("amount", amount);
        click("depositBtn");
    }

    void withdraw(String amount) {
        type("amount", amount);
        click("withdrawBtn");
    }

    void transfer(String amount, String target) {
        type("amount", amount);
        type("targetAcc", target);
        click("transferBtn");
    }

    void logout() {
        click("logoutBtn");
        waitForPage("login.html");
    }

    void checkButtons(boolean enabled) {
        assertEquals(enabled, find("depositBtn").isEnabled());
        assertEquals(enabled, find("withdrawBtn").isEnabled());
        assertEquals(enabled, find("transferBtn").isEnabled());
    }

    void checkColor(String id, String status) {
        String rgb = switch (status) {
            case "Verified" -> "39, 174, 96";
            case "Suspended" -> "230, 126, 34";
            case "Closed" -> "192, 57, 43";
            default -> "127, 140, 141";
        };
        assertTrue(find(id).getCssValue("background-color").contains(rgb));
    }

    String logLine(int index) {
        return driver.findElements(By.cssSelector("#auditLog li")).get(index).getText();
    }

    int logSize() {
        return driver.findElements(By.cssSelector("#auditLog li")).size();
    }

    // Login

    @Test
    void L_01_requiredElements() {
        open("login.html");
        assertTrue(find("clientId").isDisplayed());
        assertTrue(find("password").isDisplayed());
        assertTrue(find("roleClient").isDisplayed());
        assertTrue(find("roleAdmin").isDisplayed());
        assertTrue(find("loginBtn").isDisplayed());
        assertFalse(find("roleClient").isSelected());
        assertFalse(find("roleAdmin").isSelected());
        assertEquals("", text("error"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "L-02, ACC-1001, 1234,     Client,        dashboard.html",
            "L-06, ACC-1001, 1234,     Client,        dashboard.html",
            "L-08, ACC-9000, admin123, Administrator, admin.html",
            "L-12, ACC-9000, admin123, Administrator, admin.html"
    })
    void successfulLogin(String testId, String clientId, String pin, String role, String page) {
        login(clientId, pin, role);
        waitForPage(page);
        if (page.equals("dashboard.html")) assertEquals(clientId, text("accountNumber"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "L-03, '',       1234,      Client,        Client ID cannot be blank.",
            "L-04, XYZ-1001, 1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "L-05, ACC-123,  1234,      Client,        Invalid format. Expected format: ACC-XXXX.",
            "L-07, ACC-1001, 123,       Client,        Password must be at least 4 characters long.",
            "L-09, ACC-1001, 123456789, Client,        Password cannot exceed 8 characters.",
            "L-10, ACC-1001, 12@4,      Client,        Password must contain alphanumeric characters only.",
            "L-11, ACC-1001, 1234,      None,          Please select a user role.",
            "L-13, ACC-1001, 9999,      Client,        'Invalid credentials. Check your Client ID, password and role.'"
    })
    void failedLogin(String testId, String clientId, String pin, String role, String error) {
        checkLoginError(clientId, pin, role, error);
    }

    // Dashboard

    @Test
    void D_01_requiredElements() {
        loginAsAlice();
        assertTrue(find("clientName").isDisplayed());
        assertTrue(find("accountNumber").isDisplayed());
        assertTrue(find("balance").isDisplayed());
        assertTrue(find("statusLabel").isDisplayed());
        assertTrue(find("amount").isDisplayed());
        assertTrue(find("targetAcc").isDisplayed());
        assertTrue(find("depositBtn").isDisplayed());
        assertTrue(find("withdrawBtn").isDisplayed());
        assertTrue(find("transferBtn").isDisplayed());
        assertTrue(find("logoutBtn").isDisplayed());
        assertNotNull(find("toast"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "D-02, ACC-1001, 1234,    Alice Hassan, Verified",
            "D-03, ACC-1002, abc123,  Bob Samir,    Suspended",
            "D-04, ACC-1003, 56789,   Carol Adel,   Closed",
            "D-05, ACC-1004, Pin2026, Dina Mostafa, Unverified"
    })
    void summaryCard(String testId, String clientId, String pin, String name, String status) {
        loginAsClient(clientId, pin);
        assertEquals(name, text("clientName"));
        assertEquals(clientId, text("accountNumber"));
        assertEquals(status, text("statusLabel"));
        checkColor("statusLabel", status);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "D-06, ACC-1001, 1234,    true",
            "D-07, ACC-1002, abc123,  false",
            "D-08, ACC-1003, 56789,   false",
            "D-09, ACC-1004, Pin2026, false"
    })
    void buttonStates(String testId, String clientId, String pin, boolean enabled) {
        loginAsClient(clientId, pin);
        checkButtons(enabled);
    }

    @Test
    void D_10_balanceIsShown() {
        loginAsAlice();
        assertEquals("$500.00", text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "D-11, '',    Amount cannot be blank.",
            "D-12, abc,   Amount must be a number.",
            "D-13, -50,   Amount must be greater than zero.",
            "D-14, 0,     Amount must be greater than zero.",
            "D-16, 1.234, Amount can have at most 2 decimal places."
    })
    void invalidAmount(String testId, String amount, String error) {
        loginAsAlice();
        deposit(amount);
        assertEquals(error, text("amountError"));
        assertEquals("", text("toast"));
        assertEquals("$500.00", text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "D-15, 10.25,  $10.25,  $510.25",
            "D-17, 250.50, $250.50, $750.50"
    })
    void validDeposit(String testId, String amount, String added, String balance) {
        loginAsAlice();
        deposit(amount);
        assertEquals("Deposit successful: " + added + " added.", text("toast"));
        assertEquals("", text("amountError"));
        assertEquals(balance, text("balance"));
    }

    @Test
    void D_18_validWithdraw() {
        loginAsAlice();
        withdraw("200");
        assertEquals("Withdrawal successful: $200.00 withdrawn.", text("toast"));
        assertEquals("$300.00", text("balance"));
    }

    @Test
    void D_19_withdrawMoreThanBalance() {
        loginAsAlice();
        withdraw("500.01");
        assertEquals("Insufficient balance.", text("toast"));
        assertEquals("$500.00", text("balance"));
    }

    @Test
    void D_20_validTransfer() {
        loginAsAlice();
        transfer("100", "ACC-1002");
        assertEquals("Transfer successful: $100.00 sent to ACC-1002.", text("toast"));
        assertEquals("$400.00", text("balance"));

        logout();
        loginAsClient("ACC-1002", "abc123");
        assertEquals("$400.00", text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "D-21, ''",
            "D-22, XYZ-1001",
            "D-23, ACC-5555",
            "D-24, ACC-1001"
    })
    void invalidTarget(String testId, String target) {
        String error = switch (testId) {
            case "D-21" -> "Target account cannot be blank.";
            case "D-22" -> INVALID_FORMAT;
            default -> TARGET_NOT_FOUND;
        };

        loginAsAlice();
        transfer("100", target);
        assertEquals(error, text("targetError"));
        assertEquals("$500.00", text("balance"));
    }

    @Test
    void D_25_transferToClosedAccount() {
        loginAsAlice();
        transfer("100", "ACC-1003");
        String message = text("targetError") + text("toast");
        assertFalse(message.isEmpty());
        assertFalse(message.contains("successful"));
        assertEquals("$500.00", text("balance"));

        logout();
        loginAsClient("ACC-1003", "56789");
        assertEquals("$150.00", text("balance"));
    }

    @Test
    void D_26_transferAboveLimit() {
        loginAsAlice();
        deposit("2000");
        transfer("1000.01", "ACC-1002");
        assertEquals(TRANSFER_FAILED, text("toast"));
        assertEquals("$2500.00", text("balance"));
    }

    @Test
    void D_27_transferAboveDailyLimit() {
        loginAsAlice();
        deposit("2000");
        transfer("600", "ACC-1002");
        assertEquals("Transfer successful: $600.00 sent to ACC-1002.", text("toast"));
        transfer("400.01", "ACC-1002");
        assertEquals(TRANSFER_FAILED, text("toast"));
        assertEquals("$1900.00", text("balance"));
    }

    @Test
    void D_28_logout() {
        loginAsAlice();
        logout();
        open("dashboard.html");
        waitForPage("login.html");
    }

    // Admin

    @Test
    void A_01_requiredElements() {
        loginAsAdmin();
        String table = driver.findElement(By.tagName("table")).getText();
        assertTrue(table.contains("Account Number"));
        assertTrue(table.contains("Owner Name"));
        assertTrue(table.contains("Status"));
        assertTrue(table.contains("Actions"));
        for (int i = 1; i <= 4; i++) {
            assertTrue(find("verify-ACC-100" + i).isDisplayed());
            assertTrue(find("suspend-ACC-100" + i).isDisplayed());
            assertTrue(find("close-ACC-100" + i).isDisplayed());
            assertTrue(find("appeal-ACC-100" + i).isDisplayed());
        }
        assertEquals(0, logSize());
        assertNotNull(find("adminMsg"));
        assertTrue(find("resetBtn").isDisplayed());
        assertTrue(find("logoutBtn").isDisplayed());
    }

    @Test
    void A_02_tableContent() {
        loginAsAdmin();
        String[][] accounts = {
                {"ACC-1001", "Alice Hassan", "Verified"},
                {"ACC-1002", "Bob Samir", "Suspended"},
                {"ACC-1003", "Carol Adel", "Closed"},
                {"ACC-1004", "Dina Mostafa", "Unverified"}
        };
        assertEquals(accounts.length, driver.findElements(By.cssSelector("#accountBody tr")).size());
        for (String[] account : accounts) {
            assertTrue(text("row-" + account[0]).contains(account[1]));
            assertEquals(account[2], text("status-" + account[0]));
        }
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "A-03, ACC-1004, verify,  Unverified, Verified",
            "A-05, ACC-1004, close,   Unverified, Closed",
            "A-07, ACC-1001, suspend, Verified,   Suspended",
            "A-08, ACC-1001, close,   Verified,   Closed",
            "A-10, ACC-1002, close,   Suspended,  Closed",
            "A-11, ACC-1002, appeal,  Suspended,  Verified"
    })
    void allowedAction(String testId, String clientId, String action, String from, String to) {
        loginAsAdmin();
        assertTrue(find(action + "-" + clientId).isEnabled());
        click(action + "-" + clientId);
        assertEquals(to, text("status-" + clientId));
        checkColor("status-" + clientId, to);
        assertEquals(clientId + " is now " + to + ".", text("adminMsg"));
        assertTrue(logLine(0).contains(clientId + ": " + from + " -> " + to + " (" + action + ")"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "A-04, ACC-1004, suspend",
            "A-06, ACC-1001, verify",
            "A-09, ACC-1002, verify"
    })
    void notAllowedAction(String testId, String clientId, String action) {
        loginAsAdmin();
        String status = text("status-" + clientId);
        String message = text("adminMsg");
        String log = text("auditLog");

        assertFalse(find(action + "-" + clientId).isEnabled());
        click(action + "-" + clientId);

        assertEquals(status, text("status-" + clientId));
        assertEquals(message, text("adminMsg"));
        assertEquals(log, text("auditLog"));
    }

    @Test
    void A_12_fullLifecycle() {
        loginAsAdmin();
        String[][] steps = {
                {"verify", "Verified"},
                {"suspend", "Suspended"},
                {"appeal", "Verified"},
                {"suspend", "Suspended"},
                {"close", "Closed"}
        };
        for (String[] step : steps) {
            click(step[0] + "-ACC-1004");
            assertEquals(step[1], text("status-ACC-1004"));
        }
        assertEquals(steps.length, logSize());
        assertTrue(logLine(0).contains("(close)"));
        assertTrue(logLine(4).contains("(verify)"));
    }

    @Test
    void A_13_closedIsFinal() {
        loginAsAdmin();
        click("close-ACC-1004");
        assertFalse(find("verify-ACC-1004").isEnabled());
        assertFalse(find("suspend-ACC-1004").isEnabled());
        assertFalse(find("close-ACC-1004").isEnabled());
        assertFalse(find("appeal-ACC-1004").isEnabled());
    }

    @Test
    void A_14_suspendLocksClientDashboard() {
        loginAsAlice();
        String clientTab = driver.getWindowHandle();

        driver.switchTo().newWindow(WindowType.TAB);
        loginAsAdmin();
        click("suspend-ACC-1001");

        driver.switchTo().window(clientTab);
        wait.until(ExpectedConditions.textToBe(By.id("statusLabel"), "Suspended"));
        checkColor("statusLabel", "Suspended");
        checkButtons(false);
        assertEquals("$500.00", text("balance"));
    }

    @Test
    void A_15_resetDemoData() {
        loginAsAdmin();
        click("verify-ACC-1004");
        click("close-ACC-1001");
        click("resetBtn");
        assertEquals("Demo data reset.", text("adminMsg"));
        assertEquals("Verified", text("status-ACC-1001"));
        assertEquals("Suspended", text("status-ACC-1002"));
        assertEquals("Closed", text("status-ACC-1003"));
        assertEquals("Unverified", text("status-ACC-1004"));
        assertEquals(0, logSize());
    }

    @Test
    void A_16_logout() {
        loginAsAdmin();
        logout();
        open("admin.html");
        waitForPage("login.html");
    }
}
