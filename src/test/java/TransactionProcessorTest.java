package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box + black-box tests for TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore).
 *
 * Decision labels (for the CFG and coverage annotation table):
 *   P1 : status.equals("Closed")                       -> return false
 *   P2 : amount <= 0                                   -> return false
 *   P3 : status.equals("Suspended") && amount > 100.0  -> return false   (P3a = Suspended, P3b = amount > 100)
 *   P4 : creditScore < 600 && amount > 500.0           -> return false   (P4a = score < 600, P4b = amount > 500)
 *   Otherwise: return true
 */
class TransactionProcessorTest {

    private static final double BAL = 10000.0; // balance is not used by the method

    @Test
    void TP01_closedAccount_rejected() {
        // P1=T
        assertFalse(TransactionProcessor.validateTransactionMetrics(50, BAL, "Closed", 700));
    }

    @Test
    void TP02_zeroAmount_rejected() {
        // P1=F, P2=T (boundary: 0)
        assertFalse(TransactionProcessor.validateTransactionMetrics(0, BAL, "Verified", 700));
    }

    @Test
    void TP03_negativeAmount_rejected() {
        // P1=F, P2=T (negative)
        assertFalse(TransactionProcessor.validateTransactionMetrics(-5, BAL, "Verified", 700));
    }

    @Test
    void TP04_smallestPositiveAmount_accepted() {
        // P2=F (boundary: just above 0), all other decisions false
        assertTrue(TransactionProcessor.validateTransactionMetrics(0.01, BAL, "Verified", 700));
    }

    @Test
    void TP05_suspended_amountJustAbove100_rejected() {
        // P3a=T, P3b=T
        assertFalse(TransactionProcessor.validateTransactionMetrics(100.01, BAL, "Suspended", 700));
    }

    @Test
    void TP06_suspended_amountEqual100_accepted() {
        // P3a=T, P3b=F (boundary: exactly 100)
        assertTrue(TransactionProcessor.validateTransactionMetrics(100.00, BAL, "Suspended", 700));
    }

    @Test
    void TP07_suspended_smallAmount_accepted() {
        // P3a=T, P3b=F
        assertTrue(TransactionProcessor.validateTransactionMetrics(50, BAL, "Suspended", 700));
    }

    @Test
    void TP08_verified_largeAmount_notAffectedByP3() {
        // P3a=F (status Verified), amount > 100 -> P3 must not reject. Score ok.
        assertTrue(TransactionProcessor.validateTransactionMetrics(300, BAL, "Verified", 700));
    }

    @Test
    void TP09_lowScore_amountJustAbove500_rejected() {
        // P4a=T (599), P4b=T (500.01)
        assertFalse(TransactionProcessor.validateTransactionMetrics(500.01, BAL, "Verified", 599));
    }

    @Test
    void TP10_lowScore_amountEqual500_accepted() {
        // P4a=T, P4b=F (boundary: exactly 500)
        assertTrue(TransactionProcessor.validateTransactionMetrics(500.00, BAL, "Verified", 599));
    }

    @Test
    void TP11_scoreEqual600_amountAbove500_accepted() {
        // P4a=F (boundary: score = 600), P4b=T
        assertTrue(TransactionProcessor.validateTransactionMetrics(500.01, BAL, "Verified", 600));
    }

    @Test
    void TP12_highScore_highAmount_accepted() {
        // P4a=F, P4b=T
        assertTrue(TransactionProcessor.validateTransactionMetrics(900, BAL, "Verified", 850));
    }

    @Test
    void TP13_lowScore_smallAmount_accepted() {
        // P4a=T, P4b=F
        assertTrue(TransactionProcessor.validateTransactionMetrics(100, BAL, "Verified", 300));
    }

    @Test
    void TP14_normalTransaction_accepted() {
        // All decisions false -> return true
        assertTrue(TransactionProcessor.validateTransactionMetrics(50, BAL, "Verified", 700));
    }
}
