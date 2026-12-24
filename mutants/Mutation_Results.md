# Mutation Testing: `deposit()` and `withdraw()`

- Code under test: `src/Classes/Account.java`
- Test suite: `src/Testing_Classes/Mutation_Testing.java` (JUnit 5, 12 tests)
- Mutants: `mutants/M1` to `mutants/M8`, each with one changed line

## Task 1: Test cases

Every account starts with a balance of 100.

| ID | Test method | Precondition (status) | Input | Expected result | Expected balance | Actual result | Actual balance | Pass/Fail |
|---|---|---|---|---|---|---|---|---|
| TC01 | `testDeposit` | Verified | deposit(50) | true | 150 | true | 150 | Pass |
| TC02 | `testDepositZero` | Verified | deposit(0) | false | 100 | false | 100 | Pass |
| TC03 | `testDepositNegative` | Verified | deposit(-50) | false | 100 | false | 100 | Pass |
| TC04 | `testDepositClosed` | Closed | deposit(50) | false | 100 | false | 100 | Pass |
| TC05 | `testWithdraw` | Verified | withdraw(40) | true | 60 | true | 60 | Pass |
| TC06 | `testWithdrawTooMuch` | Verified | withdraw(150) | false | 100 | false | 100 | Pass |
| TC07 | `testWithdrawAll` | Verified | withdraw(100) | true | 0 | true | 0 | Pass |
| TC08 | `testWithdrawSuspended` | Suspended | withdraw(50) | false | 100 | false | 100 | Pass |
| TC09 | `testWithdrawClosed` | Closed | withdraw(50) | false | 100 | false | 100 | Pass |
| TC10 | `testWithdrawZero` | Verified | withdraw(0) | false | 100 | false | 100 | Pass |
| TC11 | `testWithdrawNegative` | Verified | withdraw(-50) | false | 100 | false | 100 | Pass |
| TC12 | `testWithdrawJustOver` | Verified | withdraw(100.01) | false | 100 | false | 100 | Pass |

## Task 2: Mutants

| Mutant | Method | Original statement | Mutated statement | Defect it represents | Detecting input |
|---|---|---|---|---|---|
| M1 | deposit | `amount <= 0` | `amount < 0` | A zero deposit is accepted | deposit(0) |
| M2 | deposit | `status.equals("Closed") \|\| amount <= 0` | `amount <= 0` | Deposits are accepted on a Closed account | deposit(50), Closed |
| M3 | deposit | `balance += amount` | `balance -= amount` | A deposit reduces the balance | deposit(50) |
| M4 | withdraw | `amount > balance` | `amount >= balance` | The full balance cannot be withdrawn | withdraw(100), balance 100 |
| M5 | withdraw | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Closed") \|\| amount <= 0` | A Suspended account can withdraw | withdraw(50), Suspended |
| M6 | withdraw | `balance -= amount` | `balance += amount` | A withdrawal increases the balance | withdraw(40) |
| M7 | withdraw | `amount <= 0` | `amount < 0` | A zero withdrawal is accepted | withdraw(0) |
| M8 | withdraw | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Suspended") \|\| amount <= 0` | A Closed account can withdraw | withdraw(50), Closed |

## Task 3: Kill results

The suite passes 12/12 on the original code.

| Mutant | Test input | Original result | Mutant result | Failing tests | Outcome |
|---|---|---|---|---|---|
| M1 | deposit(0), Verified | false, balance 100 | true, balance 100 | TC02 | Killed |
| M2 | deposit(50), Closed | false, balance 100 | true, balance 150 | TC04 | Killed |
| M3 | deposit(50), Verified | true, balance 150 | true, balance 50 | TC01 | Killed |
| M4 | withdraw(100), Verified | true, balance 0 | false, balance 100 | TC07 | Killed |
| M5 | withdraw(50), Suspended | false, balance 100 | true, balance 50 | TC08 | Killed |
| M6 | withdraw(40), Verified | true, balance 60 | true, balance 140 | TC05, TC07 | Killed |
| M7 | withdraw(0), Verified | false, balance 100 | true, balance 100 | TC10 | Killed |
| M8 | withdraw(50), Closed | false, balance 100 | true, balance 50 | TC09 | Killed |

No mutant survived. None is equivalent, because each one gives a different result from the original for at least one input.

M3 and M6 still return `true`, so only the balance check detects them.

## Task 4: Mutation score

| Total | Killed | Survived | Equivalent |
|---|---|---|---|
| 8 | 8 | 0 | 0 |

Mutation score = 100 × 8 / (8 − 0) = **100%**

This score covers these 8 mutants only; it does not prove the code has no defects.

## Repeating a mutant run

1. Run `Mutation_Testing` on the original code; all 12 tests pass.
2. Replace the contents of `src/Classes/Account.java` with `mutants/M1/Account.java`.
3. Run `Mutation_Testing` again and note the failing tests.
4. Restore the original with `git restore src/Classes/Account.java` and repeat for the next mutant.
