import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnector {

    private static final String DB_URL =
            "jdbc:mariadb://localhost:3306/educampus";

    public static Connection getConnection() throws SQLException {

        String username = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || password == null) {
            throw new SQLException(
                    "Database credentials are not configured.");
        }

        return DriverManager.getConnection(
                DB_URL, username, password);
    }
}
