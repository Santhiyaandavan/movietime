package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for the generated {@code main} methods.
 *
 * <p>Every screen carries its own entry point that installs the Nimbus look and feel and then shows
 * the form on the event dispatch thread, so any of them can be launched directly.
 */
class MainMethodsTest {

    private LookAndFeel originalLookAndFeel;

    @BeforeEach
    void rememberLookAndFeel() {
        requireDisplay();
        originalLookAndFeel = UIManager.getLookAndFeel();
    }

    @AfterEach
    void restoreEnvironment() throws Exception {
        disposeAllFrames();
        UIManager.setLookAndFeel(originalLookAndFeel);
    }

    @Test
    @DisplayName("home.main installs Nimbus and shows the landing screen")
    void homeMainShowsLandingScreen() throws Exception {
        home.main(new String[0]);
        flushEventQueue();

        assertEquals("Nimbus", UIManager.getLookAndFeel().getName());
        assertEquals(1, visibleFramesOfType(home.class).size());
    }

    @Test
    @DisplayName("admin.main shows the dashboard")
    void adminMainShowsDashboard() throws Exception {
        admin.main(new String[0]);
        flushEventQueue();

        assertEquals(1, visibleFramesOfType(admin.class).size());
    }

    @Test
    @DisplayName("bookticktes.main shows the booking form")
    void bookTicketsMainShowsForm() throws Exception {
        bookticktes.main(new String[0]);
        flushEventQueue();

        assertEquals(1, visibleFramesOfType(bookticktes.class).size());
    }

    @Test
    @DisplayName("moviecard.main opens the window twice")
    void movieCardMainOpensTwoWindows() throws Exception {
        moviecard.main(new String[0]);
        flushEventQueue();

        assertEquals(2, visibleFramesOfType(moviecard.class).size(),
                "moviecard.main queues the form on both SwingUtilities and EventQueue");
    }

    @Test
    @DisplayName("the admin-only screens can be launched directly")
    void adminScreensCanBeLaunched() throws Exception {
        add.main(new String[0]);
        updatemovie.main(new String[0]);
        deletemovie.main(new String[0]);
        viewmovies.main(new String[0]);
        bookingdata.main(new String[0]);
        addmovie.main(new String[0]);
        add1.main(new String[0]);
        flushEventQueue();

        for (Class<? extends javax.swing.JFrame> screen : java.util.List.of(
                add.class, updatemovie.class, deletemovie.class, viewmovies.class,
                bookingdata.class, addmovie.class, add1.class)) {
            assertTrue(visibleFramesOfType(screen).size() >= 1, screen.getSimpleName() + " did not open");
        }
    }

    private static void flushEventQueue() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
    }
}
