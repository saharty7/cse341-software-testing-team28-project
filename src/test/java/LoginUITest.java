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

// UI tests for the login screen (black-box, driven through the real Swing GUI).
// Technique: EP = Equivalence Partitioning. Each test takes one representative of an
// invalid input class and checks the exact error message shown to the user.
public class LoginUITest {

    private Robot robot;
    private FrameFixture window;

    // Launch the real application and find its window by title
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

    // Close the window so each test starts from a fresh application
    @AfterEach
    public void tearDown() {
        window.cleanUp();
        robot.cleanUp();
    }

    // EP: invalid Client ID class (does not match ACC- followed by four digits)
    @Test
    public void invalidClientIdFormatShowsError() {
        window.textBox("loginClientId").setText("ACC-1");
        window.textBox("loginPassword").setText("1234");
        window.comboBox("loginRole").selectItem(0);
        window.button("loginButton").click();
        assertEquals("Use ACC- followed by four digits.", window.label("loginError").target().getText());
    }

    // EP: invalid password class (shorter than 4 characters)
    @Test
    public void invalidPasswordFormatShowsError() {
        window.textBox("loginClientId").setText("ACC-1001");
        window.textBox("loginPassword").setText("ab");
        window.comboBox("loginRole").selectItem(0);
        window.button("loginButton").click();
        assertEquals("Enter 4\u20138 letters or numbers.", window.label("loginError").target().getText());
    }

    // EP: missing role class (no role selected)
    @Test
    public void noRoleSelectedShowsError() {
        window.textBox("loginClientId").setText("ACC-1001");
        window.textBox("loginPassword").setText("1234");
        window.button("loginButton").click();
        assertEquals("Select your role.", window.label("loginError").target().getText());
    }
}