import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Integration tests: GUI request -> ClientController -> AccountService -> Account.
// These pass on the current code.
class IntegrationTest {

    private AccountService service;
    private ClientController controller;
    private Account a1;
    private Account a2;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        a1 = new Account("ACC-1001", 2000, "Verified");
        a2 = new Account("ACC-1002", 100, "Verified");
        service.addAccount(a1);
        service.addAccount(a2);
        controller = new ClientController(service);
    }

    // ---------- deposit ----------

    @Test
    void depositSuccess() {
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 500));
        assertEquals(2500, a1.getBalance());
    }

    @Test
    void depositNegativeFails() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", -5));
        assertEquals(2000, a1.getBalance());
    }

    @Test
    void depositClosedAccountFails() {
        a1.setStatus("Closed");
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", 50));
        assertEquals(2000, a1.getBalance());
    }

    @Test
    void depositUnknownAccountFails() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-9999", 50));
    }

    // ---------- withdrawal ----------

    @Test
    void withdrawSuccess() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 500));
        assertEquals(1500, a1.getBalance());
    }

    @Test
    void withdrawInsufficientFundsFails() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1002", 500));
        assertEquals(100, a2.getBalance());
    }

    @Test
    void withdrawSuspendedFails() {
        a1.setStatus("Suspended");
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 50));
        assertEquals(2000, a1.getBalance());
    }

    // ---------- transfer ----------

    @Test
    void transferSuccess() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 300));
        assertEquals(1700, a1.getBalance());
        assertEquals(400, a2.getBalance());
    }

    @Test
    void transferExactlyLimitSucceeds() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 1000));
        assertEquals(1000, a1.getBalance());
        assertEquals(1100, a2.getBalance());
    }

    @Test
    void transferAboveLimitFails() {
        String msg = controller.handleTransfer("ACC-1001", "ACC-1002", 1000.01);
        assertTrue(msg.startsWith("Transfer failed: Check status, balance, or transfer limit"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }

    @Test
    void transferMoreThanBalanceFails() {
        String msg = controller.handleTransfer("ACC-1002", "ACC-1001", 500);
        assertTrue(msg.startsWith("Transfer failed"));
        assertEquals(100, a2.getBalance());
        assertEquals(2000, a1.getBalance());
    }

    @Test
    void transferZeroFails() {
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 0).startsWith("Transfer failed"));
    }

    @Test
    void transferSourceNotFound() {
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-9999", "ACC-1002", 50));
    }

    @Test
    void transferTargetNotFound() {
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-1001", "ACC-9999", 50));
    }

    @Test
    void transferFromSuspendedFails() {
        a1.setStatus("Suspended");
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
    }

    @Test
    void transferToClosedFails() {
        a2.setStatus("Closed");
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }
}
