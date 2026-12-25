package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-box + white-box tests for Account.deposit(), withdraw(), transfer().
 *
 * Precision assumption for BVA: smallest currency unit = 0.01.
 *
 * Branch labels used in the "Covers" comments (for the coverage annotation table):
 *   deposit : D1a = status is Closed, D1b = amount <= 0
 *   withdraw: W1a = Closed, W1b = Suspended, W1c = amount <= 0, W2 = amount > balance
 *   transfer: T1a = Closed, T1b = Suspended, T2a = amount <= 0, T2b = amount > limit,
 *             T2c = amount > balance, T3a = target null, T3b = target Closed
 */
class AccountTest {

    private static final double DELTA = 0.001;
    private static final double LIMIT = 1000.0;

    private Account account(double balance, String status) {
        return new Account("ACC-1001", balance, status);
    }

    // =====================================================================
    // DEPOSIT
    // =====================================================================

    @Test
    void BB_D01_validDeposit_verified() {
        // Covers: D1a=F, D1b=F (success path)
        Account a = account(100, "Verified");
        assertTrue(a.deposit(50));
        assertEquals(150.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_D02_zeroDeposit_rejected() {
        // Covers: D1b=T (boundary: amount = 0)
        Account a = account(100, "Verified");
        assertFalse(a.deposit(0));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_D03_negativeDeposit_rejected() {
        // Covers: D1b=T (negative partition)
        Account a = account(100, "Verified");
        assertFalse(a.deposit(-10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_D04_smallestPositiveDeposit_accepted() {
        // BVA: just above 0. Covers: success path
        Account a = account(100, "Verified");
        assertTrue(a.deposit(0.01));
        assertEquals(100.01, a.getBalance(), DELTA);
    }

    @Test
    void BB_D05_closedAccountDeposit_rejected() {
        // Covers: D1a=T
        Account a = account(100, "Closed");
        assertFalse(a.deposit(10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_D06_suspendedAccountDeposit_accepted() {
        // Spec: Suspended = view-only for withdraw/transfer; deposit is not listed as illegal.
        // Covers: success path with Suspended status
        Account a = account(100, "Suspended");
        assertTrue(a.deposit(50));
        assertEquals(150.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_D07_unverifiedAccountDeposit_shouldBeRejected_DEFECT() {
        // TA spec: Unverified = "No deposits or withdrawals permitted".
        // The code only blocks Closed, so this test is EXPECTED TO FAIL -> log as defect.
        Account a = account(100, "Unverified");
        assertFalse(a.deposit(10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    // =====================================================================
    // WITHDRAW
    // =====================================================================

    @Test
    void BB_W01_validWithdraw() {
        // Covers: W1a=F, W1b=F, W1c=F, W2=F (success path)
        Account a = account(100, "Verified");
        assertTrue(a.withdraw(40));
        assertEquals(60.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W02_withdrawEqualToBalance_accepted() {
        // BVA: amount = balance. Covers: W2=F
        Account a = account(100, "Verified");
        assertTrue(a.withdraw(100));
        assertEquals(0.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W03_withdrawJustAboveBalance_rejected() {
        // BVA: balance + 0.01. Covers: W2=T
        Account a = account(100, "Verified");
        assertFalse(a.withdraw(100.01));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W04_withdrawJustBelowBalance_accepted() {
        // BVA: balance - 0.01
        Account a = account(100, "Verified");
        assertTrue(a.withdraw(99.99));
        assertEquals(0.01, a.getBalance(), DELTA);
    }

    @Test
    void BB_W05_zeroWithdraw_rejected() {
        // Covers: W1c=T (boundary: amount = 0)
        Account a = account(100, "Verified");
        assertFalse(a.withdraw(0));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W06_negativeWithdraw_rejected() {
        // Covers: W1c=T (negative partition)
        Account a = account(100, "Verified");
        assertFalse(a.withdraw(-50));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W07_smallestPositiveWithdraw_accepted() {
        // BVA: just above 0
        Account a = account(100, "Verified");
        assertTrue(a.withdraw(0.01));
        assertEquals(99.99, a.getBalance(), DELTA);
    }

    @Test
    void BB_W08_suspendedAccountWithdraw_rejected() {
        // Covers: W1b=T
        Account a = account(100, "Suspended");
        assertFalse(a.withdraw(10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W09_closedAccountWithdraw_rejected() {
        // Covers: W1a=T
        Account a = account(100, "Closed");
        assertFalse(a.withdraw(10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    @Test
    void BB_W10_unverifiedAccountWithdraw_shouldBeRejected_DEFECT() {
        // TA spec: Unverified = no withdrawals. Code allows it -> EXPECTED TO FAIL (defect).
        Account a = account(100, "Unverified");
        assertFalse(a.withdraw(10));
        assertEquals(100.0, a.getBalance(), DELTA);
    }

    // =====================================================================
    // TRANSFER
    // =====================================================================

    @Test
    void BB_T01_validTransfer() {
        // Covers: all conditions false (success path)
        Account src = account(500, "Verified");
        Account dst = new Account("ACC-2002", 100, "Verified");
        assertTrue(src.transfer(dst, 200, LIMIT));
        assertEquals(300.0, src.getBalance(), DELTA);
        assertEquals(300.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T02_transferEqualToLimit_accepted() {
        // BVA: amount = limit. Covers: T2b=F
        Account src = account(5000, "Verified");
        Account dst = new Account("ACC-2002", 0, "Verified");
        assertTrue(src.transfer(dst, 1000.00, LIMIT));
        assertEquals(4000.0, src.getBalance(), DELTA);
        assertEquals(1000.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T03_transferJustAboveLimit_rejected() {
        // BVA: limit + 0.01. Covers: T2b=T
        Account src = account(5000, "Verified");
        Account dst = new Account("ACC-2002", 0, "Verified");
        assertFalse(src.transfer(dst, 1000.01, LIMIT));
        assertEquals(5000.0, src.getBalance(), DELTA);
        assertEquals(0.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T04_transferJustBelowLimit_accepted() {
        // BVA: limit - 0.01
        Account src = account(5000, "Verified");
        Account dst = new Account("ACC-2002", 0, "Verified");
        assertTrue(src.transfer(dst, 999.99, LIMIT));
        assertEquals(4000.01, src.getBalance(), DELTA);
        assertEquals(999.99, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T05_zeroTransfer_rejected() {
        // Covers: T2a=T (amount = 0)
        Account src = account(500, "Verified");
        Account dst = new Account("ACC-2002", 100, "Verified");
        assertFalse(src.transfer(dst, 0, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T06_negativeTransfer_rejected() {
        // Covers: T2a=T (negative)
        Account src = account(500, "Verified");
        Account dst = new Account("ACC-2002", 100, "Verified");
        assertFalse(src.transfer(dst, -20, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T07_transferJustAboveBalance_rejected() {
        // BVA: balance + 0.01 (below limit). Covers: T2c=T
        Account src = account(100, "Verified");
        Account dst = new Account("ACC-2002", 0, "Verified");
        assertFalse(src.transfer(dst, 100.01, LIMIT));
        assertEquals(100.0, src.getBalance(), DELTA);
        assertEquals(0.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T08_transferEqualToBalance_accepted() {
        // BVA: amount = balance. Covers: T2c=F
        Account src = account(100, "Verified");
        Account dst = new Account("ACC-2002", 0, "Verified");
        assertTrue(src.transfer(dst, 100, LIMIT));
        assertEquals(0.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T09_suspendedSource_rejected() {
        // Covers: T1b=T
        Account src = account(500, "Suspended");
        Account dst = new Account("ACC-2002", 100, "Verified");
        assertFalse(src.transfer(dst, 50, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T10_closedSource_rejected() {
        // Covers: T1a=T
        Account src = account(500, "Closed");
        Account dst = new Account("ACC-2002", 100, "Verified");
        assertFalse(src.transfer(dst, 50, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T11_nullTarget_rejected() {
        // Covers: T3a=T
        Account src = account(500, "Verified");
        assertFalse(src.transfer(null, 50, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
    }

    @Test
    void BB_T12_closedTarget_rejected() {
        // Covers: T3a=F, T3b=T
        Account src = account(500, "Verified");
        Account dst = new Account("ACC-2002", 100, "Closed");
        assertFalse(src.transfer(dst, 50, LIMIT));
        assertEquals(500.0, src.getBalance(), DELTA);
        assertEquals(100.0, dst.getBalance(), DELTA);
    }

    @Test
    void BB_T13_suspendedTarget_accepted() {
        // Target Suspended can still receive deposits (deposit only blocks Closed).
        Account src = account(500, "Verified");
        Account dst = new Account("ACC-2002", 100, "Suspended");
        assertTrue(src.transfer(dst, 50, LIMIT));
        assertEquals(450.0, src.getBalance(), DELTA);
        assertEquals(150.0, dst.getBalance(), DELTA);
    }
}
