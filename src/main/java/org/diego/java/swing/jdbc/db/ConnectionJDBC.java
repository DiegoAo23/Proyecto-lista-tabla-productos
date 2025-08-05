package org.diego.java.swing.jdbc.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionJDBC {

    private static String url = "jdbc:mysql://localhost:3306/swing_product";
    private static String username = "root";
    private static String password = "diego123";

    public static Connection GetConnection() throws SQLException {
        return DriverManager.
                getConnection(url,username,password);

    }
}
