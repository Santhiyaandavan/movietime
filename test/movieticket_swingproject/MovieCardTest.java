package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import java.lang.reflect.Method;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for {@link moviecard}, the card based movie list. */
class MovieCardTest {

    @BeforeEach
    void checkDisplay() {
        requireDisplay();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the window opens with an empty card list when the database is unreachable")
    void opensEmptyWithoutDatabase() {
        moviecard page = assertDoesNotThrow(() -> new moviecard());

        assertEquals("User Movies", page.getTitle());
        assertEquals(new Dimension(600, 600), page.getSize());
        assertEquals(0, ((JPanel) field(page, "cardPanel")).getComponentCount());
        assertTrue(page.isVisible(), "the constructor shows the window itself");
    }

    @Test
    @DisplayName("a card lists title, genre, date, time and duration")
    void cardRendersAllMovieAttributes() throws Exception {
        moviecard page = new moviecard();

        Method createCard = moviecard.class.getDeclaredMethod(
                "createCard", String.class, String.class, String.class, String.class, String.class);
        createCard.setAccessible(true);
        JPanel card = (JPanel) createCard.invoke(page, "DNA", "Thriller", "2025-07-08", "10:00:00", "142");

        assertEquals(5, card.getComponentCount());
        assertTrue(labelAt(card, 0).endsWith("Title: DNA"));
        assertTrue(labelAt(card, 1).endsWith("Genre: Thriller"));
        assertTrue(labelAt(card, 2).endsWith("Date: 2025-07-08"));
        assertTrue(labelAt(card, 3).endsWith("Time: 10:00:00"));
        assertTrue(labelAt(card, 4).endsWith("Duration: 142"));
    }

    private static String labelAt(JPanel card, int index) {
        return ((JLabel) card.getComponent(index)).getText();
    }
}
