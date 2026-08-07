package movieticket_swingproject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.util.function.Supplier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for the three JDBC factories: {@link connection}, {@link connection2} and
 * {@link addmovieconnection}.
 *
 * <p>None of them declare a checked exception: they swallow every failure, print it and hand back
 * {@code null}. These tests pin that contract down, because every caller in the project chains
 * straight off {@code getConnection().prepareStatement(...)} and therefore depends on it.
 */
class ConnectionFactoryTest {

    @Test
    @DisplayName("returns null instead of throwing when the driver or database is unavailable")
    void returnsNullWhenUnavailable() {
        assertNull(connection.getConnection());
        assertNull(connection2.getConnection());
        assertNull(addmovieconnection.getConnection());
    }

    @Test
    @DisplayName("repeated calls stay side-effect free")
    void repeatedCallsAreSafe() {
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 3; i++) {
                connection.getConnection();
                connection2.getConnection();
                addmovieconnection.getConnection();
            }
        });
    }

    @ParameterizedTest(name = "{0}.getConnection() is public static")
    @ValueSource(strings = {
        "movieticket_swingproject.connection",
        "movieticket_swingproject.connection2",
        "movieticket_swingproject.addmovieconnection"
    })
    void factoryMethodIsPublicStatic(String className) throws Exception {
        Method m = Class.forName(className).getDeclaredMethod("getConnection");
        assertTrue(Modifier.isPublic(m.getModifiers()), className + ".getConnection() must be public");
        assertTrue(Modifier.isStatic(m.getModifiers()), className + ".getConnection() must be static");
        assertTrue(Connection.class.isAssignableFrom(m.getReturnType()));
        assertEquals(0, m.getExceptionTypes().length,
                className + ".getConnection() must not declare checked exceptions");
    }

    @Test
    @DisplayName("the swallowed failure is reported on stdout only")
    void failureIsOnlyLogged() {
        assertTrue(logOf(connection::getConnection).length() > 0, "connection logged nothing");
        assertTrue(logOf(connection2::getConnection).length() > 0, "connection2 logged nothing");
        assertTrue(logOf(addmovieconnection::getConnection).length() > 0, "addmovieconnection logged nothing");
    }

    private static String logOf(Supplier<Connection> call) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            call.get();
        } finally {
            System.setOut(original);
        }
        return captured.toString().trim();
    }
}
