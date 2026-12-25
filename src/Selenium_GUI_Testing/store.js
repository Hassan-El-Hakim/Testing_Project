// Shared "fake backend".
//  - CREDENTIALS: the user database (ID, PIN, role). Fixed, never changes.
//  - accounts (localStorage): name, balance and status of each client. Changes at run-time.
// localStorage is shared between tabs, so the Admin page can really change
// what the Client Dashboard shows.

// ---- User database (dummy data: 4 clients, 1 administrator) ----
// PIN lengths are 4, 6, 5, 7 and 8 on purpose (4 = minimum, 8 = maximum).
const CREDENTIALS = {
    "ACC-1001": { pin: "1234",     role: "Client" },
    "ACC-1002": { pin: "abc123",   role: "Client" },
    "ACC-1003": { pin: "56789",    role: "Client" },
    "ACC-1004": { pin: "Pin2026",  role: "Client" },
    "ACC-9000": { pin: "admin123", role: "Administrator" }
};

// One client in each state of the account state diagram
const SEED = [
    { id: "ACC-1001", name: "Alice Hassan", balance: 500.0, status: "Verified" },
    { id: "ACC-1002", name: "Bob Samir",    balance: 300.0, status: "Suspended" },
    { id: "ACC-1003", name: "Carol Adel",   balance: 150.0, status: "Closed" },
    { id: "ACC-1004", name: "Dina Mostafa", balance: 0.0,   status: "Unverified" }
];

// State transition matrix (from the account state diagram)
const TRANSITIONS = {
    Unverified: { verify: "Verified", close: "Closed" },
    Verified:   { suspend: "Suspended", close: "Closed" },
    Suspended:  { appeal: "Verified", close: "Closed" },
    Closed:     {}
};

const ID_PATTERN = /^ACC-\d{4}$/;

// Credential check, done only AFTER all format rules passed
function checkCredentials(id, pin, role) {
    const c = CREDENTIALS[id];
    return !!c && c.pin === pin && c.role === role;
}

function resetData() {
    localStorage.setItem("accounts", JSON.stringify(SEED));
    localStorage.setItem("auditLog", "[]");
}
function getAccounts() {
    if (!localStorage.getItem("accounts")) resetData();
    return JSON.parse(localStorage.getItem("accounts"));
}
function saveAccounts(list) {
    localStorage.setItem("accounts", JSON.stringify(list));
}
function findAccount(id) {
    return getAccounts().find(a => a.id === id);
}
function getLog() {
    return JSON.parse(localStorage.getItem("auditLog") || "[]");
}
function addLog(message) {
    const log = getLog();
    log.unshift(new Date().toLocaleTimeString() + " - " + message);
    localStorage.setItem("auditLog", JSON.stringify(log));
}

// Session (who is logged in)
function setSession(id, role) {
    sessionStorage.setItem("session", JSON.stringify({ id: id, role: role }));
}
function getSession() {
    try { return JSON.parse(sessionStorage.getItem("session")); } catch (e) { return null; }
}
function logout() {
    sessionStorage.removeItem("session");
    window.location.href = "login.html";
}

// Apply an admin action. Illegal transitions are refused here too,
// so they are blocked even if someone bypasses the disabled buttons.
function applyTransition(id, action) {
    const list = getAccounts();
    const acc = list.find(a => a.id === id);
    if (!acc) return { ok: false, message: "Account not found." };
    const target = TRANSITIONS[acc.status][action];
    if (!target) {
        const msg = "Illegal transition: cannot " + action + " an account that is " + acc.status + ".";
        addLog("BLOCKED " + id + " - " + msg);
        return { ok: false, message: msg };
    }
    const from = acc.status;
    acc.status = target;
    saveAccounts(list);
    addLog(id + ": " + from + " -> " + target + " (" + action + ")");
    return { ok: true, message: id + " is now " + target + "." };
}