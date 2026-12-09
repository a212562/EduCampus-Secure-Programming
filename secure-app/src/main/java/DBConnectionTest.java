
import java.sql.Connection;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection conn = DBConnector.getConnection()) {

            if (conn != null && !conn.isClosed()) {
                System.out.println("Database connected successfully!");
            }

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
