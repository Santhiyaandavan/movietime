package movieticket_swingproject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads database and administrator settings from outside the source tree so that
 * no credential is compiled into the application.
 *
 * Resolution order for every key:
 *   1. environment variable (dots replaced by underscores, upper cased)
 *   2. JVM system property
 *   3. properties file pointed at by MOVIETIME_CONFIG, or ./movietime.properties
 *   4. classpath resource /movietime.properties
 */
public final class DbConfig {

    private static final String DEFAULT_FILE = "movietime.properties";
    private static final Properties FILE_PROPERTIES = loadFile();

    private DbConfig() {
    }

    private static Properties loadFile() {
        Properties props = new Properties();
        String configured = System.getenv("MOVIETIME_CONFIG");
        Path path = Paths.get(configured != null ? configured : DEFAULT_FILE);
        if (Files.isReadable(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
                return props;
            } catch (IOException ex) {
                throw new IllegalStateException("Unable to read configuration file " + path, ex);
            }
        }
        try (InputStream in = DbConfig.class.getResourceAsStream("/" + DEFAULT_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read bundled configuration", ex);
        }
        return props;
    }

    public static String get(String key, String fallback) {
        String env = System.getenv(key.replace('.', '_').toUpperCase());
        if (env != null && !env.isBlank()) {
            return env;
        }
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys;
        }
        String fromFile = FILE_PROPERTIES.getProperty(key);
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile;
        }
        return fallback;
    }

    public static String require(String key) {
        String value = get(key, null);
        if (value == null) {
            throw new IllegalStateException("Missing required configuration '" + key
                    + "'. Set the " + key.replace('.', '_').toUpperCase()
                    + " environment variable or add it to " + DEFAULT_FILE + ".");
        }
        return value;
    }

    public static String jdbcUrl() {
        return get("db.url", "jdbc:mysql://localhost:3306/movie?useSSL=true&requireSSL=false");
    }

    public static String dbUser() {
        return require("db.user");
    }

    public static String dbPassword() {
        return require("db.password");
    }
}
