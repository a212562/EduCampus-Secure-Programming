import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {

    // FLAW 6: Hardcoded database credentials
    private static final String DB_URL =
            "jdbc:mariadb://localhost:3306/educampus";

    private static final String DB_USERNAME = "admin";
    private static final String DB_PASSWORD = "admin123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DB_URL, DB_USERNAME, DB_PASSWORD);
    }
}
