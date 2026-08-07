package movieticket_swingproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Shared JDBC helpers for the application.
 */
public class Db {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static final String MOVIE_URL = "jdbc:mysql://localhost/movie";
    private static final String MOVIE_USER = "root";
    private static final String MOVIE_PASSWORD = "santhiya";

    private static final String MOVIEDB_URL = "jdbc:mysql://localhost:3306/moviedb";
    private static final String MOVIEDB_USER = "root";
    private static final String MOVIEDB_PASSWORD = "yourpassword";

    private Db() {
    }

    /** Connection to the main "movie" schema. */
    public static Connection getConnection() {
        return connect(MOVIE_URL, MOVIE_USER, MOVIE_PASSWORD);
    }

    /** Connection to the "moviedb" schema used by the movie card view. */
    public static Connection getMovieDbConnection() {
        return connect(MOVIEDB_URL, MOVIEDB_USER, MOVIEDB_PASSWORD);
    }

    private static Connection connect(String url, String user, String password) {
        Connection con = null;
        try {
            Class.forName(DRIVER);
            con = DriverManager.getConnection(url, user, password);
        } catch (Exception ex) {
            System.out.println(ex);
        }
        return con;
    }

    /** Prepares a statement on the main schema, binding the given parameters in order. */
    public static PreparedStatement prepare(String query, Object... params) throws Exception {
        PreparedStatement ps = getConnection().prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }

    /** Runs a query on the main schema and returns its result set. */
    public static ResultSet query(String query, Object... params) throws Exception {
        return prepare(query, params).executeQuery();
    }

    /** Runs an insert/update/delete on the main schema and returns the affected row count. */
    public static int update(String query, Object... params) throws Exception {
        return prepare(query, params).executeUpdate();
    }
}
