import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.field;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@code demo}, the scratch form that lives in the default package and is not reachable
 * from the application.
 *
 * <p>This test also has to live in the default package, because a class without a package cannot be
 * imported from a named one.
 */
class DemoTest {

    private demo page;

    @BeforeEach
    void openForm() {
        requireDisplay();
        page = new demo();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("the form builds and can be shown")
    void formBuilds() {
        page.setVisible(true);

        assertEquals(1, visibleFramesOfType(demo.class).size());
        assertNull(page.getContentPane().getLayout(), "the form positions its panel absolutely");
    }

    @Test
    @DisplayName("the form still carries the generated placeholder content")
    void placeholderContent() {
        assertEquals("jLabel1", ((JLabel) field(page, "jLabel1")).getText());
        assertEquals("jLabel2", ((JLabel) field(page, "jLabel2")).getText());
        assertTrue(((JPanel) field(page, "jPanel1")).getComponentCount() >= 3);
    }
}
