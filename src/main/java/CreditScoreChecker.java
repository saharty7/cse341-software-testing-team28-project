public class CreditScoreChecker {
    private static final int MIN_CREDIT_SCORE = 300;
    private static final int MAX_CREDIT_SCORE = 850;
    private static final int HIGH_VALUE_SCORE_THRESHOLD = 600;
    private static final double HIGH_VALUE_AMOUNT_THRESHOLD = 500.0;

    private String lastMessage = "";

    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        if (!"Verified".equals(accountStatus)) {
            lastMessage = "Transaction denied: Account is not Verified.";
            return false;
        }
        if (creditScore < MIN_CREDIT_SCORE || creditScore > MAX_CREDIT_SCORE) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        if (amount <= 0) {
            lastMessage = "Transaction denied: Amount must be greater than zero.";
            return false;
        }
        if (amount > HIGH_VALUE_AMOUNT_THRESHOLD && creditScore < HIGH_VALUE_SCORE_THRESHOLD) {
            lastMessage = "Transaction denied: Credit score below 600 threshold for high-value requests.";
            return false;
        }

        lastMessage = "Transaction approved.";
        return true;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}