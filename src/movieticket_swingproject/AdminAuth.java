package movieticket_swingproject;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

/**
 * Password gate for the administrator screens.
 *
 * The expected credential is never stored in source: {@code admin.password.salt} and
 * {@code admin.password.hash} are read through {@link DbConfig}. Run this class'
 * {@code main} to generate a salt/hash pair for a chosen password.
 */
public final class AdminAuth {

    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;

    private AdminAuth() {
    }

    /**
     * Prompts for the administrator password and returns true only on a match.
     * Shows an explanatory dialog when the credential has not been configured.
     */
    public static boolean promptAndVerify(java.awt.Component parent) {
        String salt;
        String expected;
        try {
            salt = DbConfig.require("admin.password.salt");
            expected = DbConfig.require("admin.password.hash");
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Admin access disabled",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        JPasswordField field = new JPasswordField();
        int action = JOptionPane.showConfirmDialog(parent, field, "Admin password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (action != JOptionPane.OK_OPTION) {
            return false;
        }

        char[] entered = field.getPassword();
        try {
            boolean ok = MessageDigest.isEqual(
                    HexFormat.of().parseHex(expected),
                    hash(entered, HexFormat.of().parseHex(salt)));
            if (!ok) {
                JOptionPane.showMessageDialog(parent, "Incorrect password", "Access denied",
                        JOptionPane.WARNING_MESSAGE);
            }
            return ok;
        } finally {
            Arrays.fill(entered, '\0');
        }
    }

    private static byte[] hash(char[] password, byte[] salt) {
        try {
            KeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | java.security.spec.InvalidKeySpecException ex) {
            throw new IllegalStateException("Unable to derive password hash", ex);
        }
    }

    /**
     * Usage: java movieticket_swingproject.AdminAuth &lt;password&gt;
     * Prints the salt and hash to copy into the configuration.
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java movieticket_swingproject.AdminAuth <password>");
            return;
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        HexFormat hex = HexFormat.of();
        System.out.println("admin.password.salt=" + hex.formatHex(salt));
        System.out.println("admin.password.hash=" + hex.formatHex(hash(args[0].toCharArray(), salt)));
    }
}
