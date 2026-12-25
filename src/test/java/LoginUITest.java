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

public class LoginUITest {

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

    @Test
    public void invalidClientIdFormatShowsError() {
        window.textBox("loginClientId").setText("ACC-1");
        window.textBox("loginPassword").setText("1234");
        window.comboBox("loginRole").selectItem(0);
        window.button("loginButton").click();
        assertEquals("Use ACC- followed by four digits.", window.label("loginError").target().getText());
    }

    @Test
    public void invalidPasswordFormatShowsError() {
        window.textBox("loginClientId").setText("ACC-1001");
        window.textBox("loginPassword").setText("ab");
        window.comboBox("loginRole").selectItem(0);
        window.button("loginButton").click();
        assertEquals("Enter 4\u20138 letters or numbers.", window.label("loginError").target().getText());
    }

    @Test
    public void noRoleSelectedShowsError() {
        window.textBox("loginClientId").setText("ACC-1001");
        window.textBox("loginPassword").setText("1234");
        window.button("loginButton").click();
        assertEquals("Select your role.", window.label("loginError").target().getText());
    }
}