package movieticket_swingproject;

import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JOptionPane;
import java.sql.ResultSet;
import net.proteanit.sql.DbUtils;

/**
 * Shared Swing helpers for the application.
 */
public class Ui {

    private Ui() {
    }

    /** Applies the Nimbus look and feel, then shows the frame created by {@code factory} on the EDT. */
    public static void launch(final Class<?> owner, final java.util.concurrent.Callable<JFrame> factory) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(owner.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    factory.call().setVisible(true);
                } catch (Exception ex) {
                    java.util.logging.Logger.getLogger(owner.getName())
                            .log(java.util.logging.Level.SEVERE, null, ex);
                }
            }
        });
    }

    /** Shows {@code next} and disposes {@code current}. */
    public static void navigate(JFrame current, JFrame next) {
        next.setVisible(true);
        current.dispose();
    }

    /** Fills {@code table} with the rows returned by {@code query}. */
    public static void loadTable(JTable table, String query, Object... params) {
        try {
            ResultSet rs = Db.query(query, params);
            table.setModel(DbUtils.resultSetToTableModel(rs));
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    /** Shows an information dialog. */
    public static void info(String message) {
        JOptionPane.showMessageDialog(null, message);
    }
}
