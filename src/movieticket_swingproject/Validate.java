package movieticket_swingproject;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

/**
 * Input checks shared by the data entry forms. Every method returns null and shows a
 * message dialog when the value is unacceptable, so callers can bail out early.
 */
public final class Validate {

    private static final Pattern SAFE_TEXT = Pattern.compile("[\\p{L}\\p{N} .,'&:!?()\\-/]{1,100}");
    private static final int MAX_SEATS = 20;

    private Validate() {
    }

    public static String text(java.awt.Component parent, String label, String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            return reject(parent, label + " is required");
        }
        if (!SAFE_TEXT.matcher(trimmed).matches()) {
            return reject(parent, label + " contains unsupported characters or is too long");
        }
        return trimmed;
    }

    public static String date(java.awt.Component parent, String label, String value) {
        String trimmed = value == null ? "" : value.trim();
        try {
            return LocalDate.parse(trimmed).toString();
        } catch (DateTimeParseException ex) {
            return reject(parent, label + " must be a date in yyyy-MM-dd format");
        }
    }

    public static String time(java.awt.Component parent, String label, String value) {
        String trimmed = value == null ? "" : value.trim();
        try {
            return LocalTime.parse(trimmed).toString();
        } catch (DateTimeParseException ex) {
            return reject(parent, label + " must be a time in HH:mm format");
        }
    }

    /** Returns the seat count, or -1 when the input is not a sensible number of seats. */
    public static int seats(java.awt.Component parent, String value) {
        try {
            int seats = Integer.parseInt(value == null ? "" : value.trim());
            if (seats < 1 || seats > MAX_SEATS) {
                JOptionPane.showMessageDialog(parent, "Seats must be between 1 and " + MAX_SEATS,
                        "Invalid input", JOptionPane.WARNING_MESSAGE);
                return -1;
            }
            return seats;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent, "Seats must be a whole number",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }

    private static String reject(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
        return null;
    }
}
