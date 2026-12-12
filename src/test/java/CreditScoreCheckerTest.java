import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class CreditScoreCheckerTest {

    private CreditScoreChecker checker;

    @BeforeEach
    void setUp() {
        checker = new CreditScoreChecker();
    }

    @Test
    void closedAccount_isRejectedImmediately() {
        assertFalse(checker.checkCreditScore(750, 200.0, "Closed"));
    }

    @Test
    void suspendedAccountWithInvalidScore_isRejectedWithoutException() {
        assertFalse(checker.checkCreditScore(200, 200.0, "Suspended"));
    }

    @Test
    void unverifiedAccount_isRejected() {
        assertFalse(checker.checkCreditScore(750, 100.0, "Unverified"));
    }

    @Test
    void scoreBelowMinimum_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkCreditScore(299, 200.0, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    void scoreAboveMaximum_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkCreditScore(851, 200.0, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    void highValueWithScoreBelow600_isDeniedWithRequiredMessage() {
        assertFalse(checker.checkCreditScore(599, 500.01, "Verified"));
        assertEquals(
                "Transaction denied: Credit score below 600 threshold for high-value requests.",
                checker.getLastMessage()
        );
    }

    @Test
    void nonPositiveAmount_isRejected() {
        assertFalse(checker.checkCreditScore(750, 0.0, "Verified"));
    }

    @ParameterizedTest
    @CsvSource({
            "300, 500.00, Verified, true",
            "850, 500.00, Verified, true",
            "350, 500.00, Verified, true",
            "600, 500.01, Verified, true",
            "750, 900.00, Verified, true",
            "599, 500.01, Verified, false",
            "750, 200.00, Closed, false",
            "750, 200.00, Suspended, false"
    })
    void creditScoreBoundaries_evaluateCorrectly(int score, double amount, String status, boolean expected) {
        assertEquals(expected, checker.checkCreditScore(score, amount, status));
    }
}