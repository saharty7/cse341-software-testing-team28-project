# AMB Banking System

A Java Swing demo for the CSE341 Software Testing, Validation and Verification project. Accounts, statements, and the admin activity log are kept in memory for the running session and reset when the app exits.

## Run locally

Open the Maven project in IntelliJ IDEA, select **JDK 23** as the project SDK, and run `AmbBankingApp.main()` from `src/main/java/AmbBankingApp.java`.

From a desktop terminal with JDK 23 and Maven:

```sh
mvn compile
java -cp target/classes AmbBankingApp
```

## Demo logins

| Role | Client ID | Password / PIN | Owner | Starting balance | Starting status |
| --- | --- | --- | --- | ---: | --- |
| Client | `ACC-1001` | `1001` | Ahmed Mohamed | $1,500.00 | Verified |
| Client | `ACC-1002` | `1002` | Mohamed Ali | $500.00 | Unverified |
| Client | `ACC-1003` | `1003` | Ali Hassan | $800.00 | Suspended |
| Client | `ACC-1004` | `1004` | Omar Khaled | $0.00 | Closed |
| Client | `ACC-1005` | `1005` | Amr Semary | $5,000.00 | Verified |
| Client | `ACC-1006` | `1006` | Beshoy Emad | $2,500.00 | Unverified |
| Client | `ACC-1007` | `1007` | Mostafa Mobasher | $3,000.00 | Verified |
| Client | `ACC-1008` | `1008` | Ahmed Elsharty | $2,000.00 | Suspended |
| Client | `ACC-1009` | `1009` | Abdelrhman Salah | $1,000.00 | Unverified |
| Client | `ACC-1010` | `1010` | Aly Badra | $4,000.00 | Verified |
| Administrator | `ACC-9000` | `admin123` | Demo administrator | | |

Log out to switch roles. For example, suspend `ACC-1001` as Administrator and sign back in as that client to see its updated status and permissions.

## Register a client

Choose **Create Account** on the login screen, enter a full name and a four-digit PIN, then enter the same PIN again. The app assigns the next Client ID starting at `ACC-1011` and a random balance between $500 and $5,000. The confirmation screen shows both. Choose **Back to Login**, then enter the PIN to sign in as the new client. The new account starts Unverified and appears in the scrollable admin account table, where the administrator can verify it.

## Demo Controls

Sign in as Administrator to access **Demo Controls** in the Admin Dashboard. These tools are for academic testing.

- **Undo** restores the session before the last successful registration, transaction, or account state change.
- **Redo** restores the result of the last undone action, including the original registration balance and both sides of a transfer. A new successful action clears the redo history.
- **Reset Demo** asks for confirmation. It restores the ten original clients, removes registered accounts, clears statements, activity, and undo/redo history, and makes `ACC-1011` the next registration ID again.

Undo and Redo restore the saved credentials, balances, statuses, statements, activity log, and next registration ID. Login and logout keep the same running session.

## Supplied code and demo behavior

- **Reject** sends `AdminReject` to the supplied `Account` class. That trigger has no implementation, so the account remains Unverified and the activity log shows the unsuccessful attempt. **Close** uses the supplied `AdminAction` trigger for Verified and Suspended accounts.
- **View Statement** displays successful transactions recorded during the current GUI session, including incoming transfers, and the current balance. The supplied code has no statement API. The demo allows Unverified clients to open this read-only display because the state model leaves their statement access unspecified.
- The client dashboard gates actions by account state and displays the exact result from `ClientController`. The controller checks the $1,000 limit per transfer and can accept transfers to Unverified or Suspended targets. `TransactionProcessor` has no role in the existing controller flow. It requires a credit score, which the demo accounts do not supply.
- `mvn test` runs the existing suite. On JDK 23, the original code and the GUI branch both ran 89 tests with the same 13 expected failures in `StateBasedTest` and `IntegrationSpecTest`.
