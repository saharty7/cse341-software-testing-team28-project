import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.Robot;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// UI tests for the client and admin dashboards (black-box, driven through the real Swing GUI).
// Technique used by each test is noted above it:
//   STATE      = State-based testing (status label and button availability per account state)
//   FUNCTIONAL = Functional check of a user action (valid-input equivalence class)
public class DashboardUITest {

    private Robot robot;
    private FrameFixture window;

    @BeforeEach
    public void setUp() {
        robot = BasicRobot.robotWithNewAwtHierarchy();
        GuiActionRunner.execute(() -> {
            AmbBankingApp.main(new String[0]);
            return null;
        });
        window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
            @Override
            protected boolean isMatching(JFrame frame) {
                return "AMB Banking System".equals(frame.getTitle()) && frame.isShowing();
            }
        }).withTimeout(10000).using(robot);
    }

    @AfterEach
    public void tearDown() {
        window.cleanUp();
        robot.cleanUp();
    }

    private void loginAsClient(String clientId, String password) {
        window.textBox("loginClientId").setText(clientId);
        window.textBox("loginPassword").setText(password);
        window.comboBox("loginRole").selectItem(0);
        window.button("loginButton").click();
    }

    private void loginAsAdmin() {
        window.textBox("loginClientId").setText("ACC-9000");
        window.textBox("loginPassword").setText("admin123");
        window.comboBox("loginRole").selectItem(1);
        window.button("loginButton").click();
    }

    // STATE: Verified account shows the "Verified" label and all actions are available
    @Test
    public void verifiedClientHasTransactionButtonsEnabled() {
        loginAsClient("ACC-1001", "1001");
        assertEquals("Verified", window.label("statusLabel").target().getText());
        assertTrue(window.button("depositButton").target().isEnabled());
        assertTrue(window.button("withdrawButton").target().isEnabled());
        assertTrue(window.button("transferButton").target().isEnabled());
        assertTrue(window.button("statementButton").target().isEnabled());
    }

    // STATE: Unverified account shows "Unverified"; transactions disabled, statement view-only
    @Test
    public void unverifiedClientHasTransactionButtonsDisabled() {
        loginAsClient("ACC-1002", "1002");
        assertEquals("Unverified", window.label("statusLabel").target().getText());
        assertFalse(window.button("depositButton").target().isEnabled());
        assertFalse(window.button("withdrawButton").target().isEnabled());
        assertFalse(window.button("transferButton").target().isEnabled());
        assertTrue(window.button("statementButton").target().isEnabled());
    }

    // STATE: Suspended account shows "Suspended"; transactions disabled, statement view-only
    @Test
    public void suspendedClientHasTransactionButtonsDisabled() {
        loginAsClient("ACC-1003", "1003");
        assertEquals("Suspended", window.label("statusLabel").target().getText());
        assertFalse(window.button("depositButton").target().isEnabled());
        assertFalse(window.button("withdrawButton").target().isEnabled());
        assertFalse(window.button("transferButton").target().isEnabled());
        assertTrue(window.button("statementButton").target().isEnabled());
    }

    // STATE: Closed account shows "Closed"; every action is disabled
    @Test
    public void closedClientHasEverythingDisabled() {
        loginAsClient("ACC-1004", "1004");
        assertEquals("Closed", window.label("statusLabel").target().getText());
        assertFalse(window.button("depositButton").target().isEnabled());
        assertFalse(window.button("withdrawButton").target().isEnabled());
        assertFalse(window.button("transferButton").target().isEnabled());
        assertFalse(window.button("statementButton").target().isEnabled());
    }

    // FUNCTIONAL: a valid deposit (valid-input class) updates the displayed balance
    @Test
    public void depositUpdatesBalance() {
        loginAsClient("ACC-1001", "1001");
        String before = window.label("balanceLabel").target().getText();
        window.textBox("txAmount").setText("100");
        window.button("depositButton").click();
        String after = window.label("balanceLabel").target().getText();
        assertNotEquals(before, after);
    }

    // FUNCTIONAL: admin login shows the accounts table with all accounts
    @Test
    public void adminLoginShowsAccountsTable() {
        loginAsAdmin();
        assertEquals(10, window.table("accountsTable").target().getRowCount());
    }
}