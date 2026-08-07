package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for {@link add}, the admin form that inserts a movie. */
class AddMovieTest {

    private add page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new add();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the screen picker lists the four auditoriums")
    void screenChoices() {
        @SuppressWarnings("unchecked")
        JComboBox<String> screen = (JComboBox<String>) field(page, "screen");
        String[] items = new String[screen.getItemCount()];
        for (int i = 0; i < items.length; i++) {
            items[i] = screen.getItemAt(i);
        }

        assertArrayEquals(new String[] {"Screen 1", "Screen 2", "Screen 3", "Screen 4"}, items);
        assertEquals("Screen 1", screen.getSelectedItem());
    }

    @Test
    @DisplayName("every movie attribute starts blank")
    void inputsStartEmpty() {
        for (String input : new String[] {"title", "genre", "language", "duration", "date", "time"}) {
            assertEquals("", ((JTextField) field(page, input)).getText(), input + " should start empty");
        }
        assertEquals("Add", ((JButton) field(page, "jButton1")).getText());
        assertEquals("Back", ((JButton) field(page, "jButton2")).getText());
    }

    @Test
    @DisplayName("Add fails quietly and keeps the entered values when the database is unreachable")
    void addWithoutDatabaseKeepsValues() {
        ((JTextField) field(page, "title")).setText("Maargan");
        ((JTextField) field(page, "genre")).setText("Thriller");
        ((JTextField) field(page, "language")).setText("Tamil");
        ((JTextField) field(page, "duration")).setText("150");
        ((JTextField) field(page, "date")).setText("2025-07-07");
        ((JTextField) field(page, "time")).setText("19:00:00");
        page.setVisible(true);

        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));

        assertTrue(page.isVisible());
        assertEquals("Maargan", ((JTextField) field(page, "title")).getText());
    }

    @Test
    @DisplayName("Add submits blank movies without validating them")
    void emptyFormIsNotValidated() {
        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));
    }

    @Test
    @DisplayName("Back returns to the dashboard and closes the form")
    void backNavigatesToAdmin() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton2ActionPerformed");

        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(page.isVisible());
    }

    @Test
    @DisplayName("the field listeners are wired but intentionally empty")
    void fieldListenersAreNoOps() {
        assertDoesNotThrow(() -> {
            fireHandler(page, "titleActionPerformed");
            fireHandler(page, "durationActionPerformed");
            fireHandler(page, "screenActionPerformed");
        });
    }
}
