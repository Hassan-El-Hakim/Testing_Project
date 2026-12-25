# TDD results: Client Credit Score Check

Code: `src/Classes/CreditScoreCheck.java`
Tests: `src/Testing_Classes/TDD_Testing.java`

| Step | What was done | Result |
|---|---|---|
| Red | Tests written, `check()` is only a stub that throws an exception | 12 failed, 0 passed |
| Green | One `if` written for each rule | 0 failed, 12 passed |
| Refactor | Numbers moved into constants | 0 failed, 12 passed |

## Test cases

| ID | Test | Score | Amount | Status | Expected |
|---|---|---|---|---|---|
| CS01 | testBestScore | 850 | 1000 | Verified | true |
| CS02 | testLowestGoodScore | 600 | 500.01 | Verified | true |
| CS03 | testLowScoreHighAmount | 599 | 500.01 | Verified | false, denied message |
| CS04 | testLowScoreSmallAmount | 599 | 500 | Verified | true |
| CS05 | testLowestValidScore | 300 | 100 | Verified | true |
| CS06 | testScoreTooLow | 299 | 100 | Verified | IllegalArgumentException, invalid score message |
| CS07 | testScoreTooHigh | 851 | 100 | Verified | IllegalArgumentException |
| CS08 | testSuspended | 700 | 100 | Suspended | false |
| CS09 | testClosed | 700 | 100 | Closed | false |
| CS10 | testUnverified | 700 | 100 | Unverified | false |
| CS11 | testSuspendedBadScore | 200 | 100 | Suspended | false, no exception |
| CS12 | testMessageCleared | 599, then 700 | 1000 | Verified | true, empty message |
