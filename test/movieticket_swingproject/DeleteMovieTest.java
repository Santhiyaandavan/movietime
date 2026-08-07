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

/**
 * Tests for {@link deletemovie}.
 *
 * <p>The Delete handler opens a modal {@code JOptionPane} confirmation before touching the
 * database, so it cannot be driven from a unit test without blocking; only its label and wiring are
 * asserted here.
 */
class DeleteMovieTest {

    private deletemovie page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new deletemovie();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the form offers Search, Delete and Back")
    void buttonsAreLabelled() {
        assertEquals("Search", ((JButton) field(page, "jButton1")).getText());
        assertEquals("Delete", ((JButton) field(page, "jButton2")).getText());
        assertEquals("Back", ((JButton) field(page, "jButton3")).getText());
    }

    @Test
    @DisplayName("the Delete button is wired to a confirmation handler")
    void deleteButtonIsWired() {
        assertEquals(1, ((JButton) field(page, "jButton2")).getActionListeners().length);
    }

    @Test
    @DisplayName("Search leaves the detail fields untouched when the lookup cannot run")
    void searchWithoutDatabaseLeavesFieldsEmpty() {
        ((JTextField) field(page, "moviename")).setText("Akkenam");

        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));

        for (String input : new String[] {"title", "genre", "language", "duration", "date", "time", "screen"}) {
            assertEquals("", ((JTextField) field(page, input)).getText(), input + " should stay empty");
        }
    }

    @Test
    @DisplayName("Back returns to the dashboard and closes the form")
    void backNavigatesToAdmin() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton3ActionPerformed");

        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(page.isVisible());
    }

    @Test
    @DisplayName("the search field listener is wired but intentionally empty")
    void searchFieldListenerIsNoOp() {
        assertDoesNotThrow(() -> fireHandler(page, "movienameActionPerformed"));
    }
}
