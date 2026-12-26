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

// UI tests for the registration screen (black-box, driven through the real Swing GUI).
// Technique: EP = Equivalence Partitioning. Each test takes one representative of an
// invalid input class and checks the exact error message shown to the user.
public class RegistrationUITest {

    private Robot robot;
    private FrameFixture window;

    // Launch the real application, find its window by title, and open the registration screen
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

        window.button("registerButton").click();
    }

    // Close the window so each test starts from a fresh application
    @AfterEach
    public void tearDown() {
        window.cleanUp();
        robot.cleanUp();
    }

    // EP: invalid name class (empty full name)
    @Test
    public void emptyNameShowsError() {
        window.textBox("regName").setText("");
        window.textBox("regPin").setText("1234");
        window.textBox("regConfirmPin").setText("1234");
        window.button("regCreateButton").click();
        assertEquals("Enter your full name.", window.label("regMessage").target().getText());
    }

    // EP: invalid PIN class (not exactly four digits)
    @Test
    public void invalidPinFormatShowsError() {
        window.textBox("regName").setText("Test User");
        window.textBox("regPin").setText("12");
        window.textBox("regConfirmPin").setText("12");
        window.button("regCreateButton").click();
        assertEquals("Enter a PIN with exactly four digits.", window.label("regMessage").target().getText());
    }

    // EP: invalid confirmation class (PIN and confirmation do not match)
    @Test
    public void mismatchedPinConfirmationShowsError() {
        window.textBox("regName").setText("Test User");
        window.textBox("regPin").setText("1234");
        window.textBox("regConfirmPin").setText("4321");
        window.button("regCreateButton").click();
        assertEquals("PIN and confirmation must match.", window.label("regMessage").target().getText());
    }
}
    