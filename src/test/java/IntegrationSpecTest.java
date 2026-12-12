import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tests that expect what the SPEC says. They FAIL on the current code = bugs to report.
class IntegrationSpecTest {

    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        service = new AccountService();
        service.addAccount(new Account("ACC-1001", 2000, "Verified"));
        service.addAccount(new Account("ACC-1002", 100, "Verified"));
        service.addAccount(new Account("ACC-2001", 100, "Unverified"));
        controller = new ClientController(service);
    }

    // BUG: message prints "$1000.0" instead of "$1,000.00"
    @Test
    void transferLimitMessageMatchesSpec() {
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.handleTransfer("ACC-1001", "ACC-1002", 1001));
    }

    // BUG: Unverified accounts must not be able to deposit
    @Test
    void unverifiedDepositRejected() {
        assertEquals("Deposit failed: Invalid amount or account closed",
                controller.handleDeposit("ACC-2001", 25));
        assertEquals(100, service.findAccount("ACC-2001").getBalance());
    }

    // BUG: the limit is per day, so a second transfer must be rejected once the total passes 1000
    @Test
    void dailyLimitAcrossTransfers() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-1002", 900));
        assertTrue(controller.handleTransfer("ACC-1001", "ACC-1002", 200).startsWith("Transfer failed"));
    }
}
