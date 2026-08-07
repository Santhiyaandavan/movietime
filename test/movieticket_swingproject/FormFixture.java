package movieticket_swingproject;

import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import org.junit.jupiter.api.Assumptions;

/**
 * Helpers shared by the form tests.
 *
 * <p>Every screen in this project is a NetBeans generated {@code JFrame} whose state lives in
 * private fields and whose behaviour lives in private {@code *ActionPerformed} handlers, so the
 * tests reach both through reflection.
 */
public final class FormFixture {

    private FormFixture() {
    }

    /** Skips the calling test when the JVM has no display available for AWT/Swing. */
    public static void requireDisplay() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
                "Swing forms need a display; run the suite through tools/run-tests.sh");
    }

    public static Object field(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("no field '" + name + "' on " + target.getClass().getName(), ex);
        }
    }

    public static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("no field '" + name + "' on " + target.getClass().getName(), ex);
        }
    }

    /** Invokes a private {@code *ActionPerformed} handler, unwrapping the reflection wrapper. */
    public static void fireHandler(Object target, String handler) throws Throwable {
        Method m;
        try {
            m = target.getClass().getDeclaredMethod(handler, java.awt.event.ActionEvent.class);
        } catch (NoSuchMethodException ex) {
            throw new AssertionError("no handler '" + handler + "' on " + target.getClass().getName(), ex);
        }
        m.setAccessible(true);
        try {
            m.invoke(target, (java.awt.event.ActionEvent) null);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    /** Disposes every frame the test opened, including follow-up windows created by handlers. */
    public static void disposeAllFrames() {
        for (Frame frame : Frame.getFrames()) {
            frame.setVisible(false);
            frame.dispose();
        }
    }

    public static List<JFrame> visibleFramesOfType(Class<? extends JFrame> type) {
        List<JFrame> found = new ArrayList<>();
        for (Frame frame : Frame.getFrames()) {
            if (type.isInstance(frame) && frame.isVisible()) {
                found.add(type.cast(frame));
            }
        }
        return found;
    }
}
