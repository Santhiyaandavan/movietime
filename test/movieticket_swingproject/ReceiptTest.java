package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.fireHandler;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import javax.swing.JLabel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for {@link receipt}, the only screen that renders data passed in by its caller. */
class ReceiptTest {

    @BeforeEach
    void checkDisplay() {
        requireDisplay();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("labels are filled from the booking passed to the constructor")
    void labelsRenderBookingDetails() {
        receipt page = new receipt("Santhiya", "3BHK", "2025-07-07", "19:00:00", "4");

        assertEquals("Name:Santhiya", text(page, "jLabel10"));
        assertEquals("Movie:3BHK", text(page, "jLabel11"));
        assertEquals("Date:2025-07-07", text(page, "jLabel12"));
        assertEquals("Time:19:00:00", text(page, "jLabel13"));
        assertEquals("Seats:4", text(page, "jLabel14"));
    }

    @Test
    @DisplayName("empty and unusual booking values are rendered verbatim")
    void handlesEmptyAndUnicodeValues() {
        receipt page = new receipt("", "மார்கன் & Co", "", "", "0");

        assertEquals("Name:", text(page, "jLabel10"));
        assertEquals("Movie:மார்கன் & Co", text(page, "jLabel11"));
        assertEquals("Seats:0", text(page, "jLabel14"));
    }

    @Test
    @DisplayName("null booking values surface as the literal 'null'")
    void nullValuesAreNotGuardedAgainst() {
        receipt page = new receipt(null, null, null, null, null);

        assertEquals("Name:null", text(page, "jLabel10"));
        assertEquals("Seats:null", text(page, "jLabel14"));
    }

    @Test
    @DisplayName("the generated no-argument constructor is unusable")
    void noArgConstructorIsRejected() throws Exception {
        Constructor<receipt> ctor = receipt.class.getDeclaredConstructor();
        ctor.setAccessible(true);

        InvocationTargetException thrown = assertThrows(InvocationTargetException.class, ctor::newInstance);
        assertTrue(thrown.getCause() instanceof UnsupportedOperationException);
    }

    @Test
    @DisplayName("HOME returns to the home screen and closes the receipt")
    void homeButtonNavigatesToHome() throws Throwable {
        receipt page = new receipt("Santhiya", "DNA", "2025-07-08", "10:00:00", "2");
        page.setVisible(true);

        fireHandler(page, "jButton2ActionPerformed");

        assertFalse(page.isVisible(), "receipt should be disposed after navigating home");
        assertEquals(1, visibleFramesOfType(home.class).size());
    }

    @Test
    @DisplayName("the second Home button is wired to an empty handler")
    void firstHomeButtonDoesNothing() throws Throwable {
        receipt page = new receipt("Santhiya", "DNA", "2025-07-08", "10:00:00", "2");
        page.setVisible(true);

        fireHandler(page, "jButton1ActionPerformed");

        assertTrue(page.isVisible(), "jButton1 has no behaviour, so the receipt stays open");
        assertTrue(visibleFramesOfType(home.class).isEmpty());
    }

    private static String text(receipt page, String fieldName) {
        return ((JLabel) field(page, fieldName)).getText();
    }
}
