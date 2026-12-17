import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Keeps the JDBC connection code separate from the graphical interface.
public class Database {
    public static Connection connect() throws SQLException {
        Properties settings = new Properties();
        // Read private connection settings from a local file, not GitHub.
        try (FileInputStream file = new FileInputStream("db.properties")) {
            settings.load(file);
        } catch (IOException ex) {
            throw new SQLException("Copy db.properties.example to db.properties and set your login.", ex);
        }
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Put the Microsoft JDBC driver JAR in the lib folder.", ex);
        }
        return DriverManager.getConnection(settings.getProperty("url"),
                settings.getProperty("user"), settings.getProperty("password"));
    }
}
