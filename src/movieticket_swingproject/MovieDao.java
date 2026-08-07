package movieticket_swingproject;

import java.sql.ResultSet;

/**
 * Database access for the "movies" table.
 */
public class MovieDao {

    /** Column order of {@link #findByTitle}: title, genre, language, duration, date, time, screen. */
    public static final int FIELD_COUNT = 7;

    private MovieDao() {
    }

    /** Returns the movie fields for {@code title}, or null when no movie matches. */
    public static String[] findByTitle(String title) {
        try {
            ResultSet rs = Db.query("select * from movies where title=?", title);
            if (!rs.next()) {
                return null;
            }
            String[] fields = new String[FIELD_COUNT];
            for (int i = 0; i < FIELD_COUNT; i++) {
                fields[i] = rs.getString(i + 2);
            }
            return fields;
        } catch (Exception ex) {
            System.out.println(ex);
            return null;
        }
    }

    /** Inserts a movie and returns true when a row was created. */
    public static boolean insert(String title, String genre, String language, String duration,
            String date, String time, String screen) {
        try {
            return Db.update("insert into movies(title,genre,language,duration,date,time,screen)"
                    + " values(?,?,?,?,?,?,?)",
                    title, genre, language, duration, date, time, screen) > 0;
        } catch (Exception ex) {
            System.out.println(ex);
            return false;
        }
    }

    /** Updates the movie identified by {@code title} and returns true when a row changed. */
    public static boolean update(String title, String genre, String language, String duration,
            String date, String time, String screen) {
        try {
            return Db.update("update movies set title=?,genre=?,language=?,duration=?,date=?,time=?,screen=?"
                    + " where title=?",
                    title, genre, language, duration, date, time, screen, title) > 0;
        } catch (Exception ex) {
            System.out.println(ex);
            return false;
        }
    }

    /** Deletes the movie identified by {@code title} and returns true when a row was removed. */
    public static boolean delete(String title) {
        try {
            return Db.update("DELETE FROM movies WHERE title=?", title) > 0;
        } catch (Exception ex) {
            System.out.println(ex);
            return false;
        }
    }
}
