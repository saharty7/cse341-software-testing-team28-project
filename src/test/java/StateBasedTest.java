import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class StateBasedTest {

    @Test
    void testUnverifiedDeposit() {
        Account account = new Account(100, "Unverified");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }


    @Test
    void testUnverifiedWithdraw() {
        Account account = new Account(100, "Unverified");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }


    @Test
    void testVerifiedDeposit() {
        Account account = new Account(100, "Verified");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(125, account.getBalance())
        );
    }

    @Test
    void testVerifiedWithdraw() {
        Account account = new Account(100, "Verified");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(75, account.getBalance())
        );
    }


    @Test
    void testSuspendedDeposit() {
        Account account = new Account(100, "Suspended");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }


    @Test
    void testSuspendedWithdraw() {
        Account account = new Account(100, "Suspended");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }


    @Test
    void testClosedDeposit() {
        Account account = new Account(100, "Closed");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }


    @Test
    void testClosedWithdraw() {
        Account account = new Account(100, "Closed");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testVerifyTransition() {
        Account account = new Account(100, "Unverified");

        account.setStatus("Verified");

        boolean deposit = account.deposit(25);
        boolean withdraw = account.withdraw(25);

        assertAll(
                () -> assertTrue(deposit),
                () -> assertTrue(withdraw),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testViolationTransition() {
        Account account = new Account(100, "Verified");

        account.setStatus("Suspended");

        boolean deposit = account.deposit(25);
        boolean withdraw = account.withdraw(25);

        assertAll(
                () -> assertFalse(deposit),
                () -> assertFalse(withdraw),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testAppealTransition() {
        Account account = new Account(100, "Suspended");

        account.setStatus("Verified");

        boolean deposit = account.deposit(25);
        boolean withdraw = account.withdraw(25);

        assertAll(
                () -> assertTrue(deposit),
                () -> assertTrue(withdraw),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testAdminActionTransition() {
        Account account = new Account(100, "Suspended");

        account.setStatus("Closed");

        boolean deposit = account.deposit(25);
        boolean withdraw = account.withdraw(25);

        assertAll(
                () -> assertFalse(deposit),
                () -> assertFalse(withdraw),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedAccountReactivation() {
        Account account = new Account(100, "Closed");

        account.setStatus("Verified");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance())
        );
    }

    private String getAccountStatus(Account account) throws Exception {
        java.lang.reflect.Field field =
                Account.class.getDeclaredField("status");

        field.setAccessible(true);

        return (String) field.get(account);
    }

    @Test
    void testUnverifiedToSuspended() throws Exception {
        Account account = new Account(100, "Unverified");

        account.setStatus("Suspended");

        assertEquals("Unverified", getAccountStatus(account));
    }

    @Test
    void testUnverifiedToClosed() throws Exception {
        Account account = new Account(100, "Unverified");

        account.setStatus("Closed");

        assertEquals("Unverified", getAccountStatus(account));
    }

    @Test
    void testVerifiedToClosed() throws Exception {
        Account account = new Account(100, "Verified");

        account.setStatus("Closed");

        assertEquals("Verified", getAccountStatus(account));
    }

    @Test
    void testClosedToSuspended() throws Exception {
        Account account = new Account(100, "Closed");

        account.setStatus("Suspended");

        assertEquals("Closed", getAccountStatus(account));
    }

    @Test
    void testClosedToUnverified() throws Exception {
        Account account = new Account(100, "Closed");

        account.setStatus("Unverified");

        assertEquals("Closed", getAccountStatus(account));
    }

    @Test
    void testVerifiedToUnverified() throws Exception {
        Account account = new Account(100, "Verified");

        account.setStatus("Unverified");

        assertEquals("Verified", getAccountStatus(account));
    }

    @Test
    void testSuspendedToUnverified() throws Exception {
        Account account = new Account(100, "Suspended");

        account.setStatus("Unverified");

        assertEquals("Suspended", getAccountStatus(account));
    }
}