package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for the two read-only report screens, {@link viewmovies} and {@link bookingdata}.
 *
 * <p>Both hand their {@code ResultSet} to {@code DbUtils.resultSetToTableModel}; with no database
 * reachable the query fails inside the handler and the generated placeholder model must survive.
 */
class TableFormsTest {

    private viewmovies movies;
    private bookingdata bookings;

    @BeforeEach
    void openForms() {
        requireDisplay();
        movies = new viewmovies();
        bookings = new bookingdata();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("viewmovies starts with the movie columns, four placeholder rows and its buttons")
    void movieReportLayout() {
        assertColumns(movies, "Title", "Genre", "Language", "Duration", "Date", "Time", "Screen");
        assertEquals(4, table(movies).getRowCount());
        assertEquals("view movies", ((JButton) field(movies, "jButton2")).getText());
        assertEquals("back", ((JButton) field(movies, "jButton1")).getText());
    }

    @Test
    @DisplayName("bookingdata starts with the booking columns and its buttons")
    void bookingReportLayout() {
        assertColumns(bookings, "Name", "Movie", "Date", "Time", "Book-seats");
        assertEquals("view booking data", ((JButton) field(bookings, "jButton2")).getText());
        assertEquals("back", ((JButton) field(bookings, "jButton1")).getText());
    }

    @Test
    @DisplayName("refreshing viewmovies keeps the placeholder model when the query cannot run")
    void movieRefreshWithoutDatabaseKeepsModel() {
        TableModel before = table(movies).getModel();

        assertDoesNotThrow(() -> fireHandler(movies, "jButton2ActionPerformed"));

        assertSame(before, table(movies).getModel());
    }

    @Test
    @DisplayName("refreshing bookingdata keeps the placeholder model when the query cannot run")
    void bookingRefreshWithoutDatabaseKeepsModel() {
        TableModel before = table(bookings).getModel();

        assertDoesNotThrow(() -> fireHandler(bookings, "jButton2ActionPerformed"));

        assertSame(before, table(bookings).getModel());
    }

    @Test
    @DisplayName("back returns to the dashboard and closes the report")
    void backNavigatesToAdmin() throws Throwable {
        movies.setVisible(true);
        fireHandler(movies, "jButton1ActionPerformed");
        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(movies.isVisible());

        disposeAllFrames();

        bookings.setVisible(true);
        fireHandler(bookings, "jButton1ActionPerformed");
        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(bookings.isVisible());
    }

    private static JTable table(JFrame page) {
        return (JTable) field(page, "details");
    }

    private static void assertColumns(JFrame page, String... expected) {
        TableModel model = table(page).getModel();
        assertEquals(expected.length, model.getColumnCount());
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], model.getColumnName(i));
        }
    }
}
