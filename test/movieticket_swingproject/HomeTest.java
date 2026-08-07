package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JButton;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for {@link home}, the landing screen. */
class HomeTest {

    private home page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new home();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the landing screen offers the admin and booking entry points")
    void buttonsAreLabelled() {
        assertEquals("Admin", ((JButton) field(page, "jButton2")).getText());
        assertEquals("Book Tickets", ((JButton) field(page, "jButton4")).getText());
    }

    @Test
    @DisplayName("the movie showcase panels are populated")
    void showcasePanelsExist() {
        for (String panel : new String[] {"jPanel1", "jPanel2", "jPanel3", "jPanel4", "jPanel5"}) {
            assertTrue(field(page, panel) instanceof javax.swing.JPanel, panel + " must be a panel");
        }
    }

    @Test
    @DisplayName("Admin opens the dashboard and closes home")
    void adminButtonOpensDashboard() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton2ActionPerformed");

        assertEquals(1, visibleFramesOfType(admin.class).size());
        assertFalse(page.isVisible());
    }

    @Test
    @DisplayName("Book Tickets opens the booking form and closes home")
    void bookButtonOpensBookingForm() throws Throwable {
        page.setVisible(true);

        fireHandler(page, "jButton4ActionPerformed");

        assertEquals(1, visibleFramesOfType(bookticktes.class).size());
        assertFalse(page.isVisible());
    }
}
