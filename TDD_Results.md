# TDD results: Client Credit Score Check

Code: `src/Classes/CreditScoreCheck.java`
Tests: `src/Testing_Classes/TDD_Testing.java`

The class was built in iterations. All of them are in `CreditScoreCheck.java`, the old ones are commented out.

| Iteration | What was done | Tests chosen | Result |
|---|---|---|---|
| 1 | Empty class | all | the tests do not compile |
| 2 | Stub, only the method name | all | 0 passed, 12 failed |
| 3 | Status rule | CS08 to CS11 | 4 passed, 8 failed |
| 4 | Score range rule | CS06, CS07 | 6 passed, 6 failed |
| 5 | Low score with a high amount | CS03 | 7 passed, 5 failed |
| 6 | Approve everything else | CS01, CS02, CS04, CS05 | 11 passed, 1 failed |
| 7 | Clear the old message | CS12 | 12 passed |
| 8 | Refactoring, the numbers have names | all | 12 passed |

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

## Connecting the check to the bank

Code: `src/Classes/ClientController.java`
Tests: `src/Testing_Classes/TDD_Integration_Testing.java`

`handleWithdrawal` and `handleTransfer` now have a version that takes the credit score. The check runs before the money moves.

| Step | What was done | Result |
|---|---|---|
| Red | Tests written, the two new methods are only stubs | 8 failed, 0 passed |
| Green | The new methods call `CreditScoreCheck` first | 0 failed, 8 passed |

The account starts with 1000.

| ID | Test | Request | Score | Status | Expected | Balance after |
|---|---|---|---|---|---|---|
| CS13 | testWithdrawGoodScore | withdraw 800 | 700 | Verified | successful | 200 |
| CS14 | testWithdrawLowScore | withdraw 800 | 599 | Verified | denied message | 1000 |
| CS15 | testWithdrawSmallAmount | withdraw 500 | 599 | Verified | successful | 500 |
| CS16 | testTransferGoodScore | transfer 800 | 700 | Verified | successful | 200 |
| CS17 | testTransferLowScore | transfer 800 | 599 | Verified | denied message | 1000 |
| CS18 | testTransferBadScore | transfer 100 | 299 | Verified | IllegalArgumentException | 1000 |
| CS19 | testTransferSuspended | transfer 100 | 700 | Suspended | failed, not verified | 1000 |
| CS20 | testWithdrawUnverified | withdraw 100 | 700 | Unverified | failed, not verified | 1000 |

## Loan requests

`handleLoanRequest` is a new method in `ClientController`. It only approves or rejects the loan, it does not add money.

| Step | What was done | Result |
|---|---|---|
| Red | 5 loan tests written, the method is only a stub | 5 failed, 8 old tests passed |
| Green | The method calls `CreditScoreCheck` | 0 failed, 13 passed |

| ID | Test | Amount | Score | Status | Expected |
|---|---|---|---|---|---|
| CS21 | testLoanGoodScore | 800 | 700 | Verified | approved |
| CS22 | testLoanLowScore | 800 | 599 | Verified | denied message |
| CS23 | testLoanBadScore | 800 | 851 | Verified | IllegalArgumentException |
| CS24 | testLoanSuspended | 800 | 700 | Suspended | failed, not verified |
| CS25 | testLoanZeroAmount | 0 | 700 | Verified | failed, invalid amount |
