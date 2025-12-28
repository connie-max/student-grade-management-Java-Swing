package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Change these if your MySQL has different credentials
    private static final String URL = "jdbc:mysql://localhost:3306/grading_system";
    private static final String USER = "root";  // Default MySQL username
    private static final String PASSWORD = "";  // Default MySQL password (empty)

    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL Driver not found!");
            e.printStackTrace();
        }

        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("✅ Connected to database: " + URL);
        return conn;
    }
}