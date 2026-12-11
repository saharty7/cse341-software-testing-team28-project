
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StateBasedTest {

    @Test
    void testUnverifiedDeposit() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Unverified", account.getStatus())
        );
    }

    @Test
    void testVerifiedDeposit() {
        Account account = new Account("ACC-1001", 100, "Verified");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(125, account.getBalance()),
                () -> assertEquals("Verified", account.getStatus())
        );
    }

    @Test
    void testSuspendedDeposit() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Suspended", account.getStatus())
        );
    }

    @Test
    void testClosedDeposit() {
        Account account = new Account("ACC-1001", 100, "Closed");

        boolean result = account.deposit(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Closed", account.getStatus())
        );
    }

    @Test
    void testZeroDeposit() {
        Account account = new Account("ACC-1001", 100, "Verified");

        boolean result = account.deposit(0);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Verified", account.getStatus())
        );
    }

    @Test
    void testUnverifiedWithdraw() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Unverified", account.getStatus())
        );
    }

    @Test
    void testVerifiedWithdraw() {
        Account account = new Account("ACC-1001", 100, "Verified");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(75, account.getBalance()),
                () -> assertEquals("Verified", account.getStatus())
        );
    }

    @Test
    void testSuspendedWithdraw() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Suspended", account.getStatus())
        );
    }

    @Test
    void testClosedWithdraw() {
        Account account = new Account("ACC-1001", 100, "Closed");

        boolean result = account.withdraw(25);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Closed", account.getStatus())
        );
    }

    @Test
    void testZeroWithdraw() {
        Account account = new Account("ACC-1001", 100, "Verified");

        boolean result = account.withdraw(0);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Verified", account.getStatus())
        );
    }

    @Test
    void testInsufficientBalanceWithdraw() {
        Account account = new Account("ACC-1001", 100, "Verified");

        boolean result = account.withdraw(125);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, account.getBalance()),
                () -> assertEquals("Verified", account.getStatus())
        );
    }

    @Test
    void testUnverifiedTransfer() {
        Account source = new Account("ACC-1001", 100, "Unverified");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 25, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Unverified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testVerifiedTransfer() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 25, 1000);

        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(75, source.getBalance()),
                () -> assertEquals(125, target.getBalance()),
                () -> assertEquals("Verified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testSuspendedTransfer() {
        Account source = new Account("ACC-1001", 100, "Suspended");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 25, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Suspended", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testClosedTransfer() {
        Account source = new Account("ACC-1001", 100, "Closed");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 25, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Closed", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testZeroTransfer() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 0, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Verified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testInsufficientBalanceTransfer() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 125, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(100, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Verified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testTransferLimit() {
        Account source = new Account("ACC-1001", 2000, "Verified");
        Account target = new Account("ACC-1002", 100, "Verified");

        boolean result = source.transfer(target, 1001, 1000);

        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2000, source.getBalance()),
                () -> assertEquals(100, target.getBalance()),
                () -> assertEquals("Verified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testDailyTransferLimit() {
        Account source = new Account("ACC-1001", 1900, "Verified");
        Account target = new Account("ACC-1002", 100, "Verified");

        AccountService service = new AccountService();

        service.addAccount(source);
        service.addAccount(target);

        ClientController controller = new ClientController(service);

        String firstTransfer =
                controller.handleTransfer("ACC-1001", "ACC-1002", 900);

        assertAll(
                () -> assertEquals("Transfer successful", firstTransfer),
                () -> assertEquals(1000, source.getBalance()),
                () -> assertEquals(1000, target.getBalance())
        );

        String secondTransfer =
                controller.handleTransfer("ACC-1001", "ACC-1002", 200);

        assertAll(
                () -> assertTrue(secondTransfer.startsWith("Transfer failed")),
                () -> assertEquals(1000, source.getBalance()),
                () -> assertEquals(1000, target.getBalance()),
                () -> assertEquals("Verified", source.getStatus()),
                () -> assertEquals("Verified", target.getStatus())
        );
    }

    @Test
    void testAdminVerify() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        account.updateStatus("Verify");

        assertAll(
                () -> assertEquals("Verified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testAdminReject() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        account.updateStatus("AdminReject");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testViolation() {
        Account account = new Account("ACC-1001", 100, "Verified");

        account.updateStatus("Violation");

        assertAll(
                () -> assertEquals("Suspended", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testVerifiedAdminClose() {
        Account account = new Account("ACC-1001", 100, "Verified");

        account.updateStatus("AdminAction");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testAppeal() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        account.updateStatus("Appeal");

        assertAll(
                () -> assertEquals("Verified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testSuspendedAdminClose() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        account.updateStatus("AdminAction");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testUnverifiedViolation() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        account.updateStatus("Violation");

        assertAll(
                () -> assertEquals("Unverified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testUnverifiedAppeal() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        account.updateStatus("Appeal");

        assertAll(
                () -> assertEquals("Unverified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testUnverifiedAdminClose() {
        Account account = new Account("ACC-1001", 100, "Unverified");

        account.updateStatus("AdminAction");

        assertAll(
                () -> assertEquals("Unverified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testVerifiedAdminVerify() {
        Account account = new Account("ACC-1001", 100, "Verified");

        account.updateStatus("Verify");

        assertAll(
                () -> assertEquals("Verified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testVerifiedAdminReject() {
        Account account = new Account("ACC-1001", 100, "Verified");

        account.updateStatus("AdminReject");

        assertAll(
                () -> assertEquals("Verified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testVerifiedAppeal() {
        Account account = new Account("ACC-1001", 100, "Verified");

        account.updateStatus("Appeal");

        assertAll(
                () -> assertEquals("Verified", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testSuspendedAdminVerify() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        account.updateStatus("Verify");

        assertAll(
                () -> assertEquals("Suspended", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testSuspendedAdminReject() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        account.updateStatus("AdminReject");

        assertAll(
                () -> assertEquals("Suspended", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testSuspendedViolation() {
        Account account = new Account("ACC-1001", 100, "Suspended");

        account.updateStatus("Violation");

        assertAll(
                () -> assertEquals("Suspended", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedAdminVerify() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.updateStatus("Verify");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedAdminReject() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.updateStatus("AdminReject");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedViolation() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.updateStatus("Violation");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedAppeal() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.updateStatus("Appeal");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testClosedAdminClose() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.updateStatus("AdminAction");

        assertAll(
                () -> assertEquals("Closed", account.getStatus()),
                () -> assertEquals(100, account.getBalance())
        );
    }

    @Test
    void testTransferToUnverified() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Unverified");

        assertFalse(source.transfer(target, 25, 1000));
        assertEquals(100, source.getBalance());
        assertEquals(100, target.getBalance());
    }

    @Test
    void testTransferToSuspended() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Suspended");

        assertFalse(source.transfer(target, 25, 1000));
        assertEquals(100, source.getBalance());
        assertEquals(100, target.getBalance());
    }

    @Test
    void testTransferToClosed() {
        Account source = new Account("ACC-1001", 100, "Verified");
        Account target = new Account("ACC-1002", 100, "Closed");

        assertFalse(source.transfer(target, 25, 1000));
        assertEquals(100, source.getBalance());
        assertEquals(100, target.getBalance());
    }

    @Test
    void testClosedSetStatus() {
        Account account = new Account("ACC-1001", 100, "Closed");

        account.setStatus("Verified");

        assertEquals("Closed", account.getStatus());
    }

    @Test
    void testWithdrawalAfterTransitions() {
        Account account = new Account("ACC-1001", 100, "Verified");

        assertTrue(account.withdraw(25));
        assertEquals(75, account.getBalance());

        account.updateStatus("Violation");

        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(25));
        assertEquals(75, account.getBalance());

        account.updateStatus("Appeal");

        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(25));
        assertEquals(50, account.getBalance());

        account.updateStatus("AdminAction");

        assertEquals("Closed", account.getStatus());
        assertFalse(account.withdraw(25));
        assertEquals(50, account.getBalance());
    }
}