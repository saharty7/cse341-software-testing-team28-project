# Mutation Testing Report - Account.deposit() / Account.withdraw()

## Task 1 - Original test suite (class AccountMutationTest)

| ID | Operation | Precondition (balance, status) | Input | Expected result | Expected balance | Actual |
|---|---|---|---|---|---|---|
| T01 | deposit | 100, Verified | 50 | true | 150 | PASS |
| T02 | deposit | 100, Verified | 0 | false | 100 | PASS |
| T03 | deposit | 100, Verified | -100 | false | 100 | PASS |
| T04 | deposit | 100, Closed | 50 | false | 100 | PASS |
| T05 | withdraw | 100, Verified | 40 | true | 60 | PASS |
| T06 | withdraw | 100, Verified | 100.01 | false | 100 | PASS |
| T07 | withdraw | 100, Suspended | 40 | false | 100 | PASS |
| T08 | withdraw | 100, Closed | 40 | false | 100 | PASS |
| T09 | withdraw | 100, Verified | 100 | true | 0 | PASS |
| T10 | withdraw | 100, Verified | 0 | false | 100 | PASS |
| T11 | withdraw | 100, Verified | -10 | false | 100 | PASS |

## Task 2 - Mutants

| ID | Target | Original statement | Mutated statement | Defect represented | Detecting input |
|---|---|---|---|---|---|
| M1 | Deposit boundary | `status.equals("Closed") \|\| amount <= 0` | `status.equals("Closed") \|\| amount < 0` | Zero deposit wrongly accepted (boundary error) | deposit(0.0) on Verified account -> expect false |
| M2 | Deposit status check | `if (status.equals("Closed") \|\| amount <= 0) {` | `if (amount <= 0) {` | Deposits allowed into Closed accounts (missing status check) | deposit(50) on Closed account -> expect false |
| M3 | Deposit calculation | `balance += amount;` | `balance -= amount;` | Deposit subtracts money instead of adding it | deposit(50) on balance 100 -> expect 150 |
| M4 | Withdrawal boundary | `if (amount > balance) {` | `if (amount >= balance) {` | Cannot withdraw the exact balance (off-by-one) | withdraw(100) on balance 100 -> expect true, balance 0 |
| M5 | Withdrawal status check | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Closed") \|\| amount <= 0` | Suspended accounts can withdraw (missing status check) | withdraw(40) on Suspended account -> expect false |
| M6 | Withdrawal calculation | `balance -= amount;` | `balance += amount;` | Withdrawal adds money instead of subtracting it | withdraw(40) on balance 100 -> expect 60 |
| M7 | Withdrawal amount check | `status.equals("Suspended") \|\| amount <= 0` | `status.equals("Suspended") \|\| amount < 0` | Zero withdrawal wrongly accepted (boundary error) | withdraw(0.0) on Verified account -> expect false |
| M8 | Deposit status check (wrong state) | `if (status.equals("Closed") \|\| amount <= 0) {` | `if (status.equals("Suspended") \|\| amount <= 0) {` | Wrong state blocked: Suspended blocked, Closed allowed | deposit(50) on Closed account -> expect false |
| M9 | Withdrawal condition order | `status.equals("Closed") \|\| status.equals("Suspended") \|\| amount <= 0` | `status.equals("Suspended") \|\| status.equals("Closed") \|\| amount <= 0` | Operands of || swapped (no behavioral change) | none - no input can distinguish it |

## Task 3 - Killing the mutants

| Mutant | Test input | Original result | Mutant result | Outcome | Killed by |
|---|---|---|---|---|---|
| M1 | deposit(0.0) on Verified account -> expect false | PASS (all 11) | FAIL | Killed | zeroDeposit |
| M2 | deposit(50) on Closed account -> expect false | PASS (all 11) | FAIL | Killed | depositIntoClosedAccount |
| M3 | deposit(50) on balance 100 -> expect 150 | PASS (all 11) | FAIL | Killed | validDeposit |
| M4 | withdraw(100) on balance 100 -> expect true, balance 0 | PASS (all 11) | FAIL | Killed | withdrawEqualToBalance |
| M5 | withdraw(40) on Suspended account -> expect false | PASS (all 11) | FAIL | Killed | withdrawFromSuspendedAccount |
| M6 | withdraw(40) on balance 100 -> expect 60 | PASS (all 11) | FAIL | Killed | validWithdrawal, withdrawEqualToBalance |
| M7 | withdraw(0.0) on Verified account -> expect false | PASS (all 11) | FAIL | Killed | zeroWithdrawal |
| M8 | deposit(50) on Closed account -> expect false | PASS (all 11) | FAIL | Killed | depositIntoClosedAccount |
| M9 | none - no input can distinguish it | PASS (all 11) | PASS | Equivalent | - |

### Equivalent mutant justification

- **M9**: || is commutative and both operands are side-effect-free String.equals() calls, so the condition has exactly the same truth value for every input.

## Task 4 - Mutation score

Mutation Score = 100 x Killed / (Total - Equivalent)

= 100 x 8 / (9 - 1) = **100.00%**
