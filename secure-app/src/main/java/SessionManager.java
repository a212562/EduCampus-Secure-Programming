
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class SessionManager extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int SESSION_TIMEOUT = 900;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null ||
                username.trim().isEmpty() || password.isEmpty()) {

            response.sendRedirect(
                request.getContextPath() + "/?error=1"
            );
            return;
        }

        try {
            String sql = "SELECT id, username, password_hash, role " +
                         "FROM users WHERE username = ?";

            try (Connection connection = DBConnector.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, username.trim());

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        String storedHash =
                                result.getString("password_hash");

                        if (storedHash != null &&
                                BCrypt.checkpw(password, storedHash)) {

                            // Invalidate any existing session
                            HttpSession oldSession =
                                    request.getSession(false);

                            if (oldSession != null) {
                                oldSession.invalidate();
                            }

                            // Create a new authenticated session
                            HttpSession session =
                                    request.getSession(true);

                            session.setAttribute(
                                "authenticatedUser",
                                result.getString("username")
                            );

                            session.setAttribute(
                                "userRole",
                                result.getString("role")
                            );

                            session.setMaxInactiveInterval(
                                SESSION_TIMEOUT
                            );

                            response.sendRedirect(
                                request.getContextPath() +
                                "/dashboard.jsp"
                            );

                            return;
                        }
                    }
                }
            }

            // Invalid username or password
            response.sendRedirect(
                request.getContextPath() + "/?error=1"
            );

        } catch (SQLException e) {

            getServletContext().log(
                "Database authentication error", e
            );

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to process login at this time."
            );
        }
    }
}
