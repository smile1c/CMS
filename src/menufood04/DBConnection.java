package menufood04;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

public class DBConnection {
    public Connection con;

    String url = "jdbc:mysql://localhost:3306/restaurantei";
    String user = "root";
    String pass = "smillna12123";

    public Connection mkDataBase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(DBConnection.class.getName()).log(Level.SEVERE, "MySQL JDBC Driver not found!", ex);
            JOptionPane.showMessageDialog(null, "MySQL JDBC Driver not found. Please add the JAR file to your project.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            con = null;
        } catch (SQLException ex) {
            Logger.getLogger(DBConnection.class.getName()).log(Level.SEVERE,
                    "Database connection error! Check URL, username, and password.", ex);
            JOptionPane.showMessageDialog(null,
                    "Failed to connect to the database. Check your MySQL server and connection details.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            con = null;
        }
        return con;
    }
}