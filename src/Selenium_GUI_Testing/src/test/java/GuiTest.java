// Selenium + JUnit 5 GUI tests for the Smart Banking pages.
// The HTML files must be in the same folder as pom.xml. Run:  mvn test
// Each test carries the Test ID from GUI_Test_Cases.xlsx.
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

class GuiTest {
    static WebDriver driver; //remote control for Chrome

    //browser setup
    @BeforeAll
    static void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        //run without displaying its graphical window
        if (System.getenv("HEADLESS") != null) options.addArguments("--headless=new", "--no-sandbox");
        if (System.getenv("CHROME_BIN") != null) options.setBinary(System.getenv("CHROME_BIN"));
        driver = new ChromeDriver(options);
    }

    @AfterAll
    static void closeBrowser() {
        if (driver != null) driver.quit();
    }

    @BeforeEach
    void freshData() {   // every test starts with one tab and fresh data
        List<String> tabs = new ArrayList<>(driver.getWindowHandles());
        for (int i = 1; i < tabs.size(); i++) {
            driver.switchTo().window(tabs.get(i));
            driver.close();
        }
        driver.switchTo().window(tabs.get(0));
        open("login.html");
        js("localStorage.clear(); sessionStorage.clear();");
    }

    //helpers
    //opens an HTML page
    static void open(String page) { driver.get(Path.of(page).toAbsolutePath().toUri().toString()); }
    //find element
    static WebElement el(String id) { return driver.findElement(By.id(id)); }

    static String text(String id) { return el(id).getText(); }
    static void click(String id) { el(id).click(); }
    //execute JavaScript directly inside the browser
    static Object js(String script) { return ((JavascriptExecutor) driver).executeScript(script); }
    //Enter text
    static void typeIn(String id, String value) {
        el(id).clear();
        el(id).sendKeys(value);
    }
    //wait for js processing before checking the result
    static void waitFor(BooleanSupplier condition) {
        new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> condition.getAsBoolean());
    }
    //whether the browser has navigated to the expected page
    static void waitForPage(String page) { waitFor(() -> driver.getCurrentUrl().endsWith(page)); }

    static void submitLogin(String id, String pin, String role) {
        typeIn("clientId", id);
        typeIn("password", pin);
        if (role.equals("Client")) click("roleClient");
        if (role.equals("Administrator")) click("roleAdmin");
        click("loginBtn");
    }

    // skip the login screen (login has its own tests)
    static void openAs(String id) {
        boolean admin = id.equals("ACC-9000");
        open("login.html");
        js("setSession('" + id + "', '" + (admin ? "Administrator" : "Client") + "')");
        open(admin ? "admin.html" : "dashboard.html");
    }

    static long storedBalance(String id) {
        return ((Number) js("return findAccount('" + id + "').balance")).longValue();
    }

    static List<Boolean> enabled() {
        return Stream.of("depositBtn", "withdrawBtn", "transferBtn", "toggleBalanceBtn")
                .map(id -> el(id).isEnabled()).toList();
    }

    static void assertColor(String status, String id) {
        String rgb = switch (status) {
            case "Verified" -> "39, 174, 96";
            case "Suspended" -> "230, 126, 34";
            case "Closed" -> "192, 57, 43";
            default -> "127, 140, 141";
        };
        assertTrue(el(id).getCssValue("background-color").contains(rgb));
    }

    //LOGIN
    static final String BLANK = "Client ID cannot be blank.";
    static final String FORMAT = "Invalid format. Expected format: ACC-XXXX.";
    static final String SHORT = "Password must be at least 4 characters long.";
    static final String LONG = "Password cannot exceed 8 characters.";
    static final String CHARS = "Password must contain alphanumeric characters only.";
    static final String ROLE = "Please select a user role.";
    static final String BAD = "Invalid credentials. Check your Client ID, password and role.";

    static Arguments row(Object... values) { return Arguments.of(values); }

    // test id, client id, password, role, expected error or page
    static Stream<Arguments> loginCases() {
        String c = "Client", a = "Administrator", dash = "dashboard.html", adm = "admin.html";
        return Stream.of(
                row("L-02", "ACC-1001", "1234", c, dash),
                row("L-03", "", "1234", c, BLANK),
                row("L-04", "   ", "1234", c, FORMAT),
                row("L-05", "ACC-100", "1234", c, FORMAT),
                row("L-06", "ACC-10011", "1234", c, FORMAT),
                row("L-07", "ACC-", "1234", c, FORMAT),
                row("L-08", "XYZ-1001", "1234", c, FORMAT),
                row("L-09", "acc-1001", "1234", c, FORMAT),
                row("L-10", "ACC-10A1", "1234", c, FORMAT),
                row("L-11", "ACC1001", "1234", c, FORMAT),
                row("L-12", "ACC-10@1", "1234", c, FORMAT),
                row("L-13", " ACC-1001", "1234", c, FORMAT),
                row("L-14", "ACC-1001", "", c, SHORT),
                row("L-15", "ACC-1001", "123", c, SHORT),
                row("L-16", "ACC-1001", "1234", c, dash),
                row("L-17", "ACC-1003", "56789", c, dash),
                row("L-18", "ACC-1002", "abc123", c, dash),
                row("L-19", "ACC-1004", "Pin2026", c, dash),
                row("L-20", "ACC-9000", "admin123", a, adm),
                row("L-21", "ACC-1001", "123456789", c, LONG),
                row("L-22", "ACC-1001", "12@4", c, CHARS),
                row("L-23", "ACC-1001", "ab cd", c, CHARS),
                row("L-24", "ACC-1001", "1234", "", ROLE),
                row("L-25", "ACC-1003", "56789", c, dash),
                row("L-26", "ACC-9000", "admin123", a, adm),
                row("L-27", "ACC-5555", "1234", c, BAD),
                row("L-28", "ACC-1001", "9999", c, BAD),
                row("L-29", "ACC-1001", "abc123", c, BAD),
                row("L-30", "ACC-1001", "1234", a, BAD),
                row("L-31", "ACC-9000", "admin123", c, BAD),
                row("L-32", "ACC-9000", "ADMIN123", a, BAD),
                row("L-33", "ACC-9000", "9999", a, BAD),
                row("L-34", "", "1", "", BLANK),
                row("L-35", "ACC-1", "123456789", c, FORMAT),
                row("L-36", "ACC-1001", "1", "", SHORT),
                row("L-37", "ACC-1001", "1@3", c, SHORT),
                row("L-38", "ACC-1001", "12345678@", c, LONG),
                row("L-39", "ACC-1001", "9999", "", ROLE));
    }

    @Test
    void L_01_elements() {
        for (String id : List.of("clientId", "password", "roleClient", "roleAdmin", "loginBtn"))
            assertTrue(el(id).isDisplayed());
        assertFalse(el("roleClient").isSelected());
        assertFalse(el("roleAdmin").isSelected());
        assertEquals("", text("error"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("loginCases")
    void login(String tid, String id, String pin, String role, String expected) {
        submitLogin(id, pin, role);
        if (expected.endsWith(".html")) {
            waitForPage(expected);
            if (tid.equals("L-02")) assertEquals(id, text("accountNumber"));
        } else {
            assertEquals(expected, text("error"));
            assertTrue(driver.getCurrentUrl().endsWith("login.html"));
            assertNull(js("return getSession()"));
        }
    }

    @Test
    void L_40_new_error_replaces_old() {
        submitLogin("", "", "");
        assertEquals(BLANK, text("error"));
        submitLogin("ACC-1001", "12", "Client");
        assertEquals(SHORT, text("error"));
    }

    @Test
    void L_41_login_after_error() {
        submitLogin("", "", "");
        submitLogin("ACC-1001", "1234", "Client");
        waitForPage("dashboard.html");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"L-42,dashboard.html,failed", "L-43,dashboard.html,none", "L-44,admin.html,none",
            "L-45,admin.html,ACC-1001", "L-46,dashboard.html,ACC-9000"})
    void directAccess(String tid, String page, String who) {
        if (who.equals("failed")) submitLogin("ACC-1001", "9999", "Client");
        else if (!who.equals("none")) openAs(who);
        open(page);
        waitForPage("login.html");
    }

    // ==================== DASHBOARD ====================
    static final String MASK = "\u2022".repeat(6);

    @Test
    void D_01_elements() {
        openAs("ACC-1001");
        for (String id : List.of("clientName", "accountNumber", "balance", "statusLabel", "toggleBalanceBtn",
                "amount", "targetAcc", "depositBtn", "withdrawBtn", "transferBtn", "logoutBtn"))
            assertTrue(el(id).isDisplayed());
        assertNotNull(el("toast"));   // hidden until there is a message
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-02,ACC-1001,Alice Hassan,Verified", "D-03,ACC-1002,Bob Samir,Suspended",
            "D-04,ACC-1003,Carol Adel,Closed", "D-05,ACC-1004,Dina Mostafa,Unverified"})
    void summary(String tid, String id, String name, String status) {
        openAs(id);
        assertEquals(name, text("clientName"));
        assertEquals(id, text("accountNumber"));
        assertEquals(status, text("statusLabel"));
        assertColor(status, "statusLabel");
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-06,ACC-1001,true,true", "D-07,ACC-1002,false,true",
            "D-08,ACC-1003,false,false", "D-09,ACC-1004,false,false"})
    void buttons(String tid, String id, boolean money, boolean show) {
        openAs(id);
        assertEquals(List.of(money, money, money, show), enabled());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-10,ACC-1001,0,mask", "D-11,ACC-1001,1,$500.00", "D-12,ACC-1001,2,mask",
            "D-13,ACC-1002,1,$300.00", "D-14,ACC-1003,0,Unavailable", "D-15,ACC-1004,0,Unavailable"})
    void balanceVisibility(String tid, String id, int clicks, String shown) {
        openAs(id);
        for (int i = 0; i < clicks; i++) click("toggleBalanceBtn");
        assertEquals(shown.equals("mask") ? MASK : shown, text("balance"));
        if (shown.equals("Unavailable")) assertFalse(el("toggleBalanceBtn").isEnabled());
        else assertEquals(shown.startsWith("$") ? "Hide balance" : "Show balance", text("toggleBalanceBtn"));
    }

    @Test
    void D_16_reload_hides_balance() {
        openAs("ACC-1001");
        click("toggleBalanceBtn");
        driver.navigate().refresh();
        assertEquals(MASK, text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-17,ACC-1002,deposit,Suspended,300", "D-18,ACC-1002,withdraw,Suspended,300",
            "D-19,ACC-1002,transfer,Suspended,300", "D-20,ACC-1003,deposit withdraw transfer,Closed,150",
            "D-21,ACC-1004,deposit withdraw transfer,Unverified,0"})
    void bypassDisabledButtons(String tid, String id, String actions, String status, long balance) {
        openAs(id);
        typeIn("amount", "10");
        typeIn("targetAcc", "ACC-1001");
        for (String action : actions.split(" ")) {
            js("perform('" + action + "')");
            assertEquals("Action not allowed: account is " + status + ".", text("toast"));
            assertEquals(balance, storedBalance(id));
        }
    }

    static final String NUMBER = "Amount must be a number.";
    static final String ZERO = "Amount must be greater than zero.";

    // test id, amount, button, expected error
    static Stream<Arguments> amountCases() {
        return Stream.of(
                row("D-22", "", "deposit", "Amount cannot be blank."),
                row("D-23", "abc", "deposit", NUMBER), row("D-24", "12abc", "deposit", NUMBER),
                row("D-25", "$100", "deposit", NUMBER), row("D-26", "1e3", "deposit", NUMBER),
                row("D-27", "-5", "deposit", ZERO), row("D-28", "-0.01", "deposit", ZERO),
                row("D-29", "0", "deposit", ZERO), row("D-30", "0.00", "deposit", ZERO),
                row("D-31", "1.234", "deposit", "Amount can have at most 2 decimal places."),
                row("D-32", "abc", "withdraw", NUMBER), row("D-33", "-5", "transfer", ZERO),
                row("D-50", "0", "transfer", ZERO));
    }

    static void start() {
        openAs("ACC-1001");
        click("toggleBalanceBtn");
    }

    static void act(String action, String amount, String target) {
        typeIn("amount", amount);
        if (action.equals("transfer")) typeIn("targetAcc", target);
        click(action + "Btn");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("amountCases")
    void invalidAmount(String tid, String amount, String action, String error) {
        start();
        act(action, amount, "ACC-1002");
        assertEquals(error, text("amountError"));
        assertEquals("", text("toast"));
        assertEquals("$500.00", text("balance"));
    }

    static final String FAIL = "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
    static final String NO_MONEY = "Insufficient balance.";

    static String sent(String amount) { return "Transfer successful: $" + amount + " sent to ACC-1002."; }

    // test id, money deposited first, steps "button amount [target]" split by ';', last toast, final balance
    static Stream<Arguments> moneyCases() {
        return Stream.of(
                row("D-34", "", "deposit 0.01", "Deposit successful: $0.01 added.", "$500.01"),
                row("D-35", "", "deposit 250.50", "Deposit successful: $250.50 added.", "$750.50"),
                row("D-37", "", "deposit abc;deposit 10", "Deposit successful: $10.00 added.", "$510.00"),
                row("D-38", "", "withdraw 200", "Withdrawal successful: $200.00 withdrawn.", "$300.00"),
                row("D-39", "", "withdraw 500", "Withdrawal successful: $500.00 withdrawn.", "$0.00"),
                row("D-40", "", "withdraw 500.01", NO_MONEY, "$500.00"),
                row("D-41", "", "withdraw 600", NO_MONEY, "$500.00"),
                row("D-42", "", "withdraw 500;withdraw 0.01", NO_MONEY, "$0.00"),
                row("D-43", "", "transfer 100", sent("100.00"), "$400.00"),
                row("D-49", "", "transfer 100 ACC-1004", "Transfer successful: $100.00 sent to ACC-1004.", "$400.00"),
                row("D-51", "", "transfer 500", sent("500.00"), "$0.00"),
                row("D-52", "", "transfer 600", FAIL, "$500.00"),
                row("D-53", "2000", "transfer 1000", sent("1000.00"), "$1500.00"),
                row("D-54", "2000", "transfer 1000.01", FAIL, "$2500.00"),
                row("D-55", "2000", "transfer 600;transfer 400", sent("400.00"), "$1500.00"),
                row("D-56", "2000", "transfer 600;transfer 400.01", FAIL, "$1900.00"),
                row("D-57", "2000", "transfer 1000;transfer 0.01", FAIL, "$1500.00"),
                row("D-58", "2000", "transfer 1000.01;transfer 1000", sent("1000.00"), "$1500.00"),
                row("D-59", "2000", "withdraw 500;deposit 100;transfer 1000", sent("1000.00"), "$1100.00"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("moneyCases")
    void transactions(String tid, String extra, String steps, String toast, String balance) {
        start();
        if (!extra.isEmpty()) act("deposit", extra, "");
        for (String step : steps.split(";")) {
            String[] p = step.split(" ");
            act(p[0], p[1], p.length > 2 ? p[2] : "ACC-1002");
        }
        assertEquals(toast, text("toast"));
        assertEquals(balance, text("balance"));
        assertEquals("", text("amountError"));
        if (tid.equals("D-43")) assertEquals(400, storedBalance("ACC-1002"));
    }

    @Test
    void D_36_amount_with_spaces() {
        start();
        act("deposit", " 100 ", "");
        assertEquals("Deposit successful: $100.00 added.", text("toast"));
        assertEquals("$600.00", text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-44,'',Target account cannot be blank.",
            "D-45,ACC-12,Invalid format. Expected format: ACC-XXXX.",
            "D-46,ACC-5555,Target account not found or not available.",
            "D-47,ACC-1001,Target account not found or not available.",
            "D-48,ACC-1003,Target account not found or not available."})
    void invalidTarget(String tid, String target, String error) {
        start();
        act("transfer", "100", target);
        assertEquals(error, text("targetError"));
        assertEquals("$500.00", text("balance"));
    }

    @Test
    void D_60_daily_total_resets() {
        start();
        act("deposit", "2000", "");
        act("transfer", "1000", "ACC-1002");
        js("const a = getAccounts(); a[0].daily.date = '2000-01-01'; saveAccounts(a);");
        act("transfer", "1000", "ACC-1002");
        assertEquals(sent("1000.00"), text("toast"));
        assertEquals("$500.00", text("balance"));
    }

    @Test
    void D_61_data_is_stored() {
        start();
        act("deposit", "100", "");
        driver.navigate().refresh();
        click("toggleBalanceBtn");
        assertEquals("$600.00", text("balance"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"D-62,ACC-1001,dashboard.html", "A-33,ACC-9000,admin.html"})
    void logout(String tid, String id, String page) {
        openAs(id);
        click("logoutBtn");
        waitForPage("login.html");
        open(page);
        waitForPage("login.html");
    }

    // ==================== ADMIN ====================
    static final List<String> ACTIONS = List.of("verify", "suspend", "close", "appeal");

    static String status(String id) { return text("status-" + id); }

    static List<String> log() {
        return driver.findElements(By.cssSelector("#auditLog li")).stream().map(WebElement::getText).toList();
    }

    @Test
    void A_01_elements() {
        openAs("ACC-9000");
        List<String> heads = driver.findElements(By.tagName("th")).stream().map(WebElement::getText).toList();
        assertEquals(List.of("Account Number", "Owner Name", "Status", "Actions"), heads);
        for (int n = 1; n <= 4; n++)
            for (String action : ACTIONS) assertTrue(el(action + "-ACC-100" + n).isDisplayed());
        assertTrue(log().isEmpty());
        assertTrue(el("resetBtn").isDisplayed() && el("logoutBtn").isDisplayed());
    }

    @Test
    void A_02_A_03_table_and_colors() {
        openAs("ACC-9000");
        assertEquals(4, driver.findElements(By.cssSelector("#accountBody tr")).size());
        String[][] rows = {{"ACC-1001", "Alice Hassan", "Verified"}, {"ACC-1002", "Bob Samir", "Suspended"},
                {"ACC-1003", "Carol Adel", "Closed"}, {"ACC-1004", "Dina Mostafa", "Unverified"}};
        for (String[] r : rows) {
            assertTrue(text("row-" + r[0]).contains(r[1]));
            assertEquals(r[2], status(r[0]));
            assertColor(r[2], "status-" + r[0]);
        }
    }

    // state transition table: test id, account, action, new status
    @ParameterizedTest(name = "{0}")
    @CsvSource({"A-04,ACC-1004,verify,Verified", "A-06,ACC-1004,close,Closed",
            "A-09,ACC-1001,suspend,Suspended", "A-10,ACC-1001,close,Closed",
            "A-14,ACC-1002,close,Closed", "A-15,ACC-1002,appeal,Verified"})
    void legalTransition(String tid, String id, String action, String next) {
        openAs("ACC-9000");
        String old = status(id);
        assertTrue(el(action + "-" + id).isEnabled());
        click(action + "-" + id);
        assertEquals(next, status(id));
        assertColor(next, "status-" + id);
        assertEquals(id + " is now " + next + ".", text("adminMsg"));
        assertTrue(log().get(0).endsWith(id + ": " + old + " -> " + next + " (" + action + ")"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"A-05,ACC-1004,suspend", "A-07,ACC-1004,appeal", "A-08,ACC-1001,verify",
            "A-11,ACC-1001,appeal", "A-12,ACC-1002,verify", "A-13,ACC-1002,suspend",
            "A-16,ACC-1003,verify", "A-17,ACC-1003,suspend", "A-18,ACC-1003,close",
            "A-19,ACC-1003,appeal"})
    void illegalTransition(String tid, String id, String action) {
        openAs("ACC-9000");
        String old = status(id);
        assertFalse(el(action + "-" + id).isEnabled());
        assertEquals(false, js("return doAction('" + id + "', '" + action + "')"));
        assertEquals(old, status(id));
        assertEquals("Illegal transition: cannot " + action + " an account that is " + old + ".", text("adminMsg"));
        assertTrue(log().get(0).contains("BLOCKED " + id));
    }

    @Test
    void A_20_A_21_full_path() {
        openAs("ACC-9000");
        String[][] path = {{"verify", "Verified"}, {"suspend", "Suspended"}, {"appeal", "Verified"},
                {"suspend", "Suspended"}, {"close", "Closed"}};
        for (String[] step : path) {
            click(step[0] + "-ACC-1004");
            assertEquals(step[1], status("ACC-1004"));
        }
        assertEquals(5, log().size());
        assertTrue(log().get(0).contains("(close)") && log().get(4).contains("(verify)"));
        for (String action : ACTIONS) assertFalse(el(action + "-ACC-1004").isEnabled());
    }

    @Test
    void A_22_label_updates_at_once() {
        openAs("ACC-9000");
        click("suspend-ACC-1001");
        assertEquals("Suspended", status("ACC-1001"));
        assertColor("Suspended", "status-ACC-1001");
    }

    // returns {admin tab, client tab}
    static String[] twoTabs(String client) {
        openAs(client);
        String clientTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        openAs("ACC-9000");
        return new String[] {driver.getWindowHandle(), clientTab};
    }

    // test id, client, admin click before, show balance, action, new status, money buttons, show button
    @ParameterizedTest(name = "{0}")
    @CsvSource({"A-23,ACC-1001,none,false,suspend,Suspended,false,true",
            "A-24,ACC-1001,suspend,false,appeal,Verified,true,true",
            "A-25,ACC-1004,none,false,verify,Verified,true,true",
            "A-26,ACC-1001,none,true,close,Closed,false,false"})
    void twoTabSync(String tid, String id, String before, boolean showFirst, String action,
                    String next, boolean money, boolean show) {
        String[] tabs = twoTabs(id);
        if (!before.equals("none")) click(before + "-" + id);
        driver.switchTo().window(tabs[1]);
        if (showFirst) click("toggleBalanceBtn");
        driver.switchTo().window(tabs[0]);
        click(action + "-" + id);
        driver.switchTo().window(tabs[1]);
        waitFor(() -> text("statusLabel").equals(next));
        assertEquals(List.of(money, money, money, show), enabled());
        assertColor(next, "statusLabel");
        if (id.equals("ACC-1004")) {
            click("toggleBalanceBtn");
            assertEquals("$0.00", text("balance"));
        }
        if (next.equals("Closed")) assertEquals("Unavailable", text("balance"));
    }

    @Test
    void A_27_action_right_after_suspend() {
        String[] tabs = twoTabs("ACC-1001");
        click("suspend-ACC-1001");
        driver.switchTo().window(tabs[1]);
        typeIn("amount", "5");
        js("perform('deposit')");
        assertEquals("Action not allowed: account is Suspended.", text("toast"));
        assertEquals(500, storedBalance("ACC-1001"));
    }

    @Test
    void A_28_A_29_log_order_and_format() {
        openAs("ACC-9000");
        click("verify-ACC-1004");
        assertTrue(log().get(0).matches(".*\\d+:\\d\\d:\\d\\d.* - ACC-1004: Unverified -> Verified \\(verify\\)"));
        click("suspend-ACC-1004");
        assertTrue(log().get(0).contains("(suspend)") && log().get(1).contains("(verify)"));
    }

    @Test
    void A_30_blocked_is_logged() {
        openAs("ACC-9000");
        js("doAction('ACC-1004', 'appeal')");
        assertTrue(log().get(0).contains("BLOCKED ACC-1004 - Illegal transition"));
    }

    @Test
    void A_31_A_32_reload_and_reset() {
        openAs("ACC-9000");
        click("verify-ACC-1004");
        driver.navigate().refresh();
        assertEquals(1, log().size());
        click("resetBtn");
        assertEquals("Demo data reset.", text("adminMsg"));
        assertEquals("Unverified", status("ACC-1004"));
        assertTrue(log().isEmpty());
    }
}