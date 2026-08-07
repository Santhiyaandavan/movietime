package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import javax.swing.JButton;
import javax.swing.JTextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for {@link updatemovie}, the search-then-edit admin form. */
class UpdateMovieTest {

    private updatemovie page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new updatemovie();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the form offers Search, Change and Admin")
    void buttonsAreLabelled() {
        assertEquals("Search", ((JButton) field(page, "jButton1")).getText());
        assertEquals("Change", ((JButton) field(page, "jButton2")).getText());
        assertEquals("Admin", ((JButton) field(page, "jButton3")).getText());
    }

    @Test
    @DisplayName("Search leaves the detail fields untouched when the lookup cannot run")
    void searchWithoutDatabaseLeavesFieldsEmpty() {
        ((JTextField) field(page, "moviename")).setText("Phoniex");

        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));

        for (String input : new String[] {"title", "genre", "language", "duration", "date", "time", "screen"}) {
            assertEquals("", ((JTextField) field(page, input)).getText(), input + " should stay empty");
        }
    }

    @Test
    @DisplayName("Change fails quietly and keeps the edited values when the update cannot run")
    void changeWithoutDatabaseKeepsValues() {
        ((JTextField) field(page, "title")).setText("Phoniex");
        ((JTextField) field(page, "screen")).setText("Screen 2");

        assertDoesNotThrow(() -> fireHandler(page, "jButton2ActionPerformed"));

        assertEquals("Phoniex", ((JTextField) field(page, "title")).getText());
        assertEquals("Screen 2", ((JTextField) field(page, "screen")).getText());
    }

    @Test
    @DisplayName("Admin returns to the dashboard and closes the form")
    void adminNavigatesToDashboard() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton3ActionPerformed");

        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(page.isVisible());
    }

    @Test
    @DisplayName("the field listeners are wired but intentionally empty")
    void fieldListenersAreNoOps() {
        assertDoesNotThrow(() -> {
            fireHandler(page, "genreActionPerformed");
            fireHandler(page, "durationActionPerformed");
            fireHandler(page, "dateActionPerformed");
            fireHandler(page, "screenActionPerformed");
        });
    }
}
