
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {

    // FLAW 6: Hardcoded database credentials
    private static final String DB_URL =
            "jdbc:mariadb://localhost:3306/educampus_vulnerable";

    private static final String DB_USERNAME = "admin";
    private static final String DB_PASSWORD = "admin123";

    public static Connection getConnection() throws SQLException {

        try {
            // Explicitly load MariaDB JDBC Driver
            Class.forName("org.mariadb.jdbc.Driver");

        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MariaDB JDBC Driver not found.", e);
        }

        return DriverManager.getConnection(
                DB_URL, DB_USERNAME, DB_PASSWORD);
    }
}
