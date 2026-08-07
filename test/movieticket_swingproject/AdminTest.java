package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import javax.swing.JButton;
import javax.swing.JFrame;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tests for {@link admin}, the dashboard that routes to every management screen. */
class AdminTest {

    private admin page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new admin();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("every dashboard button is labelled")
    void buttonsAreLabelled() {
        assertEquals("Home", label("jButton1"));
        assertEquals("Add Movie", label("jButton3"));
        assertEquals(" Update Movie Details", label("jButton4"));
        assertEquals("Delete Movie", label("jButton5"));
        assertEquals("View All Movies", label("jButton6"));
        assertEquals("View User Bookings", label("jButton7"));
    }

    @ParameterizedTest(name = "{0} opens {1}")
    @CsvSource({
        "jButton1ActionPerformed, movieticket_swingproject.home",
        "jButton3ActionPerformed, movieticket_swingproject.add",
        "jButton4ActionPerformed, movieticket_swingproject.updatemovie",
        "jButton5ActionPerformed, movieticket_swingproject.deletemovie",
        "jButton6ActionPerformed, movieticket_swingproject.viewmovies",
        "jButton7ActionPerformed, movieticket_swingproject.bookingdata"
    })
    void navigatesAndClosesItself(String handler, String targetClassName) throws Throwable {
        @SuppressWarnings("unchecked")
        Class<? extends JFrame> target = (Class<? extends JFrame>) Class.forName(targetClassName);
        page.setVisible(true);

        fireHandler(page, handler);

        assertEquals(1, visibleFramesOfType(target).size(), "expected one visible " + targetClassName);
        assertFalse(page.isVisible(), "the dashboard should close when it hands over");
    }

    private String label(String fieldName) {
        return ((JButton) field(page, fieldName)).getText();
    }
}
