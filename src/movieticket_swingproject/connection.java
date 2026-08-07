/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package movieticket_swingproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Admin
 */
public class connection {

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DbConfig.jdbcUrl(), DbConfig.dbUser(), DbConfig.dbPassword());
    }
}
