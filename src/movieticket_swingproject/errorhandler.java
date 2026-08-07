/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package movieticket_swingproject;

import java.awt.Component;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 *
 * @author Admin
 */
public class errorhandler {

    private static final Logger LOGGER = Logger.getLogger(errorhandler.class.getName());

    private errorhandler() {
    }

    public static void report(Component parent, String action, Throwable cause) {
        LOGGER.log(Level.SEVERE, action, cause);
        JOptionPane.showMessageDialog(parent, action + ":\n" + describe(cause), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String describe(Throwable cause) {
        String message = cause.getMessage();
        return message == null || message.isEmpty() ? cause.getClass().getName() : message;
    }
}
