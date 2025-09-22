package automobile;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyConnection {

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // ✅ Make sure "auto" is your actual DB name
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/auto", 
                "root",        // your DB username
                "dhivin27"     // your DB password
            );
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return con;
    }
}
