import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Mutation Testing - Task 1: original test suite for Account.deposit() and Account.withdraw().
 * Every test also verifies the balance after the operation.
 */
class AccountMutationTest {

    private static final double DELTA = 0.0001;

    private Account account(double balance, String status) {
        return new Account("ACC-001", balance, status);
    }

    // ---------------- deposit() ----------------

    @Test
    @DisplayName("T01 valid deposit into Verified account")
    void validDeposit() {
        Account acc = account(100.0, "Verified");
        assertTrue(acc.deposit(50.0));
        assertEquals(150.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T02 zero deposit is rejected")
    void zeroDeposit() {
        Account acc = account(100.0, "Verified");
        assertFalse(acc.deposit(0.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T03 negative deposit is rejected")
    void negativeDeposit() {
        Account acc = account(100.0, "Verified");
        assertFalse(acc.deposit(-100.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T04 deposit into Closed account is rejected")
    void depositIntoClosedAccount() {
        Account acc = account(100.0, "Closed");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    // ---------------- withdraw() ----------------

    @Test
    @DisplayName("T05 valid withdrawal from Verified account")
    void validWithdrawal() {
        Account acc = account(100.0, "Verified");
        assertTrue(acc.withdraw(40.0));
        assertEquals(60.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T06 withdrawal greater than balance is rejected")
    void withdrawGreaterThanBalance() {
        Account acc = account(100.0, "Verified");
        assertFalse(acc.withdraw(100.01));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T07 withdrawal from Suspended account is rejected")
    void withdrawFromSuspendedAccount() {
        Account acc = account(100.0, "Suspended");
        assertFalse(acc.withdraw(40.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T08 withdrawal from Closed account is rejected")
    void withdrawFromClosedAccount() {
        Account acc = account(100.0, "Closed");
        assertFalse(acc.withdraw(40.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T09 withdrawal equal to balance succeeds and leaves zero")
    void withdrawEqualToBalance() {
        Account acc = account(100.0, "Verified");
        assertTrue(acc.withdraw(100.0));
        assertEquals(0.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T10 zero withdrawal is rejected")
    void zeroWithdrawal() {
        Account acc = account(100.0, "Verified");
        assertFalse(acc.withdraw(0.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }

    @Test
    @DisplayName("T11 negative withdrawal is rejected")
    void negativeWithdrawal() {
        Account acc = account(100.0, "Verified");
        assertFalse(acc.withdraw(-10.0));
        assertEquals(100.0, acc.getBalance(), DELTA);
    }
}
