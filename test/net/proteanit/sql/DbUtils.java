package net.proteanit.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/**
 * Test-only stand-in for the {@code rs2xml.jar} class of the same name.
 *
 * <p>The production sources ({@code admin}, {@code viewmovies}, {@code bookingdata}) compile
 * against rs2xml, which is not published to any public artifact repository and is referenced in
 * {@code nbproject/project.properties} through an absolute local path. This class is compiled into
 * the test class path only so the suite can build anywhere; it is never packaged with the
 * application and does not shadow the real jar at runtime when the jar is on the class path.
 */
public final class DbUtils {

    private DbUtils() {
    }

    public static TableModel resultSetToTableModel(ResultSet rs) throws Exception {
        ResultSetMetaData meta = rs.getMetaData();
        int columns = meta.getColumnCount();

        Vector<String> names = new Vector<>();
        for (int i = 1; i <= columns; i++) {
            names.add(meta.getColumnName(i));
        }

        Vector<Vector<Object>> rows = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columns; i++) {
                row.add(rs.getObject(i));
            }
            rows.add(row);
        }

        return new DefaultTableModel(rows, names);
    }
}
