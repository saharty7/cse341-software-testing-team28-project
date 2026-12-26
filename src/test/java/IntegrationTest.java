import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Integration tests: GUI request -> ClientController -> AccountService -> Account.
// Black-box tests derived from the project description.
// Technique used by each test is noted above it:
//   EP    = Equivalence Partitioning (valid / invalid input classes)
//   BVA   = Boundary Value Analysis (amount boundaries: 0, 0.01, balance, transfer limit 1000)
//   STATE = State-based testing (illegal state/action pairs from the state table)
//   EG    = Error Guessing (unknown accounts)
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

    // EP: valid deposit class
    @Test
    void depositSuccess() {
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 500));
        assertEquals(2500, a1.getBalance());
    }

    // EP: invalid deposit class (negative amount)
    @Test
    void depositNegativeFails() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", -5));
        assertEquals(2000, a1.getBalance());
    }

    // BVA: on the lower boundary (0) is invalid
    @Test
    void depositZeroFails() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", 0));
        assertEquals(2000, a1.getBalance());
    }

    // STATE: Closed account cannot deposit (also the EP class "deposit in Closed -> fail")
    @Test
    void depositClosedAccountFails() {
        a1.setStatus("Closed");
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-1001", 50));
        assertEquals(2000, a1.getBalance());
    }

    // EG: account that does not exist
    @Test
    void depositUnknownAccountFails() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-9999", 50));
    }

    // ---------- withdrawal ----------

    // EP: valid withdrawal class
    @Test
    void withdrawSuccess() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 500));
        assertEquals(1500, a1.getBalance());
    }

    // BVA: withdrawing exactly the balance is valid
    @Test
    void withdrawExactBalanceSucceeds() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1002", 100));
        assertEquals(0, a2.getBalance());
    }

    // EP: invalid withdrawal class (amount greater than balance)
    @Test
    void withdrawInsufficientFundsFails() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1002", 500));
        assertEquals(100, a2.getBalance());
    }

    // EP: invalid withdrawal class (negative amount)
    @Test
    void withdrawNegativeFails() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", -50));
        assertEquals(2000, a1.getBalance());
    }

    // BVA: on the lower boundary (0) is invalid
    @Test
    void withdrawZeroFails() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 0));
        assertEquals(2000, a1.getBalance());
    }

    // STATE: Suspended account cannot withdraw
    @Test
    void withdrawSuspendedFails() {
        a1.setStatus("Suspended");
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 50));
        assertEquals(2000, a1.getBalance());
    }

    // STATE: Closed account cannot withdraw
    @Test
    void withdrawClosedAccountFails() {
        a1.setStatus("Closed");
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-1001", 50));
        assertEquals(2000, a1.getBalance());
    }

    // EG: account that does not exist
    @Test
    void withdrawUnknownAccountFails() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-9999", 50));
    }

    // ---------- transfer ----------

    // EP: valid transfer class
    @Test
    void transferSuccess() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 300));
        assertEquals(1700, a1.getBalance());
        assertEquals(400, a2.getBalance());
    }

    // BVA: just above the lower boundary (0.01) is valid
    @Test
    void transferSmallestValidAmountSucceeds() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 0.01));
        assertEquals(1999.99, a1.getBalance(), 0.001);
        assertEquals(100.01, a2.getBalance(), 0.001);
    }

    // BVA: exactly on the upper boundary (1000) is valid
    @Test
    void transferExactlyLimitSucceeds() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 1000));
        assertEquals(1000, a1.getBalance());
        assertEquals(1100, a2.getBalance());
    }

    // BVA: just above the upper boundary (1000.01) is invalid
    @Test
    void transferAboveLimitFails() {
        String msg = controller.handleTransfer("ACC-1001", "ACC-1002", 1000.01);
        assertTrue(msg.startsWith("Transfer failed: Check status, balance, or transfer limit"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }

    // EP: invalid transfer class (amount greater than balance)
    @Test
    void transferMoreThanBalanceFails() {
        String msg = controller.handleTransfer("ACC-1002", "ACC-1001", 500);
        assertTrue(msg.startsWith("Transfer failed"));
        assertEquals(100, a2.getBalance());
        assertEquals(2000, a1.getBalance());
    }

    // BVA: on the lower boundary (0) is invalid
    @Test
    void transferZeroFails() {
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 0).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }

    // EP: invalid transfer class (negative amount)
    @Test
    void transferNegativeFails() {
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", -50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }

    // EG: source account does not exist
    @Test
    void transferSourceNotFound() {
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-9999", "ACC-1002", 50));
    }

    // EG: target account does not exist
    @Test
    void transferTargetNotFound() {
        assertEquals("Transfer failed: Account not found",
                controller.handleTransfer("ACC-1001", "ACC-9999", 50));
    }

    // STATE: Suspended account cannot transfer
    @Test
    void transferFromSuspendedFails() {
        a1.setStatus("Suspended");
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
    }

    // STATE: Closed account cannot send a transfer
    @Test
    void transferFromClosedFails() {
        a1.setStatus("Closed");
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }

    // STATE: Closed account cannot receive a transfer
    @Test
    void transferToClosedFails() {
        a2.setStatus("Closed");
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 50).startsWith("Transfer failed"));
        assertEquals(2000, a1.getBalance());
        assertEquals(100, a2.getBalance());
    }
}