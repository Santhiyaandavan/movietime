package movieticket_swingproject;

import static movieticket_swingproject.FormFixture.disposeAllFrames;
import static movieticket_swingproject.FormFixture.requireDisplay;
import static movieticket_swingproject.FormFixture.visibleFramesOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import javax.swing.JFrame;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Construction tests for the screens nothing navigates to yet ({@link addmovie}, {@link add1}) and
 * for the application entry point.
 *
 * <p>They are still shipped, so a broken generated form should fail the build rather than only
 * showing up the first time somebody wires the screen in.
 */
class UnusedScreensTest {

    @BeforeEach
    void checkDisplay() {
        requireDisplay();
    }

    @AfterEach
    void closeFrames() {
        disposeAllFrames();
    }

    @Test
    @DisplayName("addmovie builds and can be shown")
    void addMovieFormBuilds() {
        JFrame page = assertDoesNotThrow(() -> new addmovie());
        page.setVisible(true);
        assertNotNull(page.getContentPane());
        assertEquals(1, visibleFramesOfType(addmovie.class).size());
    }

    @Test
    @DisplayName("add1 builds and can be shown")
    void add1FormBuilds() {
        JFrame page = assertDoesNotThrow(() -> new add1());
        page.setVisible(true);
        assertEquals(1, visibleFramesOfType(add1.class).size());
    }

    @Test
    @DisplayName("the declared main class starts and exits without doing anything")
    void mainClassIsAStub() {
        assertDoesNotThrow(() -> Movieticket_swingproject.main(new String[0]));
    }
}
