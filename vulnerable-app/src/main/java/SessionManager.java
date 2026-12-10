import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet("/login")
public class SessionManager extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Authenticate user
        if (authenticate(username, password)) {

            // VULNERABILITY 1:
            // Reuses the existing session ID without regenerating it
            HttpSession session = request.getSession();

            session.setAttribute("authenticatedUser", username);

            // VULNERABILITY 2:
            // Disables the session idle timeout
            session.setMaxInactiveInterval(-1);

            response.getWriter().println("Login successful!");

        } else {
            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Invalid username or password"
            );
        }
    }

    // Database authentication for vulnerable application
    private boolean authenticate(String username, String password) {

        if (username == null || password == null) {
            return false;
        }

        // Intentionally vulnerable SQL query for demonstration
        String sql = "SELECT * FROM users WHERE username = '"
                     + username + "' AND password = '"
                     + password + "'";

        try (Connection connection = DBConnector.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            return result.next();

        } catch (Exception e) {
            getServletContext().log("Authentication error", e);
            return false;
        }
    }
}
