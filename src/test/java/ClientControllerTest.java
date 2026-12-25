package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Black-box tests for ClientController (messages + transfer limit), using a real AccountService.
 */
class ClientControllerTest {

    private static final double DELTA = 0.001;

    private AccountService service;
    private ClientController controller;
    private Account verified;   // ACC-1001, balance 5000
    private Account verified2;  // ACC-2002, balance 100
    private Account suspended;  // ACC-3003, balance 5000

    @BeforeEach
    void setUp() {
        service = new AccountService();
        verified = new Account("ACC-1001", 5000, "Verified");
        verified2 = new Account("ACC-2002", 100, "Verified");
        suspended = new Account("ACC-3003", 5000, "Suspended");
        service.addAccount(verified);
        service.addAccount(verified2);
        service.addAccount(suspended);
        controller = new ClientController(service);
    }

    // ---------------- Deposit ----------------

    @Test
    void C01_deposit_success() {
        assertEquals("Deposit successful", controller.handleDeposit("ACC-1001", 100));
        assertEquals(5100.0, verified.getBalance(), DELTA);
    }

    @Test
    void C02_deposit_negativeAmount_failsWithMessage() {
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-1001", -5));
        assertEquals(5000.0, verified.getBalance(), DELTA);
    }

    @Test
    void C03_deposit_unknownAccount_failsWithMessage() {
        assertEquals("Deposit failed: Invalid amount or account closed", controller.handleDeposit("ACC-9999", 50));
    }

    // ---------------- Withdrawal ----------------

    @Test
    void C04_withdraw_success() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("ACC-1001", 100));
        assertEquals(4900.0, verified.getBalance(), DELTA);
    }

    @Test
    void C05_withdraw_insufficientFunds_failsWithMessage() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-2002", 100.01));
        assertEquals(100.0, verified2.getBalance(), DELTA);
    }

    @Test
    void C06_withdraw_unknownAccount_failsWithMessage() {
        assertEquals("Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount",
                controller.handleWithdrawal("ACC-9999", 10));
    }

    // ---------------- Transfer ----------------

    @Test
    void C07_transfer_success() {
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-2002", 200));
        assertEquals(4800.0, verified.getBalance(), DELTA);
        assertEquals(300.0, verified2.getBalance(), DELTA);
    }

    @Test
    void C08_transfer_sourceNotFound() {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-9999", "ACC-2002", 50));
    }

    @Test
    void C09_transfer_targetNotFound() {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer("ACC-1001", "ACC-9999", 50));
    }

    @Test
    void C10_transfer_amountEqualToLimit_accepted() {
        // BVA: exactly 1000.00
        assertEquals("Transfer successful", controller.handleTransfer("ACC-1001", "ACC-2002", 1000.00));
        assertEquals(4000.0, verified.getBalance(), DELTA);
        assertEquals(1100.0, verified2.getBalance(), DELTA);
    }

    @Test
    void C11_transfer_amountJustAboveLimit_rejected() {
        // BVA: 1000.01 -> rejected, balances unchanged
        String msg = controller.handleTransfer("ACC-1001", "ACC-2002", 1000.01);
        assertTrue(msg.startsWith("Transfer failed: Check status, balance, or transfer limit"));
        assertEquals(5000.0, verified.getBalance(), DELTA);
        assertEquals(100.0, verified2.getBalance(), DELTA);
    }

    @Test
    void C12_transfer_overLimit_messageMatchesTASpec_DEFECT() {
        // TA spec message: 'Transfer failed: Check status, balance, or transfer limit ($1,000.00)'
        // The code builds the text with "$" + 1000.0 -> "($1000.0)", so this test is EXPECTED TO FAIL (defect).
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.handleTransfer("ACC-1001", "ACC-2002", 1000.01));
    }

    @Test
    void C13_transfer_suspendedSource_rejected() {
        String msg = controller.handleTransfer("ACC-3003", "ACC-2002", 50);
        assertTrue(msg.startsWith("Transfer failed: Check status, balance, or transfer limit"));
        assertEquals(5000.0, suspended.getBalance(), DELTA);
        assertEquals(100.0, verified2.getBalance(), DELTA);
    }
}
