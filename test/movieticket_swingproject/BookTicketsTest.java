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

/** Tests for {@link bookticktes}, the customer facing booking form. */
class BookTicketsTest {

    private bookticktes page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new bookticktes();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the movie, date and time choices are the hard coded catalogue")
    void comboBoxesExposeTheHardCodedCatalogue() {
        assertArrayEquals(new String[] {"3BHK", "Paranthu Po", "Phoniex", "Akkenam", "Maargan", "DNA"},
                items("movie"));
        assertArrayEquals(new String[] {"10:00:00", "14:30:00", "19:00:00", "23:00:00"}, items("time"));
        assertArrayEquals(new String[] {"2025-07-07", "2025-07-08"}, items("date"));
    }

    @Test
    @DisplayName("the form opens with the first catalogue entry selected and empty inputs")
    void defaultsAreTheFirstEntries() {
        assertEquals("3BHK", combo("movie").getSelectedItem());
        assertEquals("10:00:00", combo("time").getSelectedItem());
        assertEquals("2025-07-07", combo("date").getSelectedItem());
        assertEquals("", ((JTextField) field(page, "name")).getText());
        assertEquals("", ((JTextField) field(page, "seats")).getText());
    }

    @Test
    @DisplayName("the action buttons are labelled Book and Back")
    void buttonsAreLabelled() {
        assertEquals("Book", ((JButton) field(page, "jButton1")).getText());
        assertEquals("Back", ((JButton) field(page, "jButton2")).getText());
    }

    @Test
    @DisplayName("Book fails quietly and keeps the form open when the database is unreachable")
    void bookingWithoutDatabaseKeepsFormOpen() {
        ((JTextField) field(page, "name")).setText("Santhiya");
        ((JTextField) field(page, "seats")).setText("3");
        page.setVisible(true);

        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));

        assertTrue(page.isVisible(), "the booking form must stay open when the insert fails");
        assertTrue(visibleFramesOfType(receipt.class).isEmpty(), "no receipt without a stored booking");
    }

    @Test
    @DisplayName("Book accepts non-numeric seat counts without validation")
    void seatCountIsNotValidated() {
        ((JTextField) field(page, "name")).setText("");
        ((JTextField) field(page, "seats")).setText("not-a-number");

        assertDoesNotThrow(() -> fireHandler(page, "jButton1ActionPerformed"));
    }

    @Test
    @DisplayName("Back returns to the home screen and closes the booking form")
    void backNavigatesToHome() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton2ActionPerformed");

        assertFalse(page.isVisible());
        assertEquals(1, visibleFramesOfType(home.class).size());
    }

    @Test
    @DisplayName("the combo box listeners are wired but intentionally empty")
    void comboListenersAreNoOps() {
        assertEquals(1, combo("movie").getActionListeners().length);
        assertEquals(1, combo("time").getActionListeners().length);
        assertDoesNotThrow(() -> {
            fireHandler(page, "movieActionPerformed");
            fireHandler(page, "timeActionPerformed");
            fireHandler(page, "nameActionPerformed");
            fireHandler(page, "seatsActionPerformed");
        });
        assertEquals("3BHK", combo("movie").getSelectedItem());
    }

    @SuppressWarnings("unchecked")
    private JComboBox<String> combo(String name) {
        return (JComboBox<String>) field(page, name);
    }

    private String[] items(String name) {
        JComboBox<String> box = combo(name);
        String[] values = new String[box.getItemCount()];
        for (int i = 0; i < values.length; i++) {
            values[i] = box.getItemAt(i);
        }
        return values;
    }
}
