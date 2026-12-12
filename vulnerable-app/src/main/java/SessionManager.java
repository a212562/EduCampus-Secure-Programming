
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class SessionManager extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null ||
                username.trim().isEmpty() || password.isEmpty()) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Username and password are required."
            );
            return;
        }

        try {
            if (authenticate(username.trim(), password)) {

                // FLAW 2A: Session Fixation
                // Reuses the existing session without regenerating its ID.
                HttpSession session = request.getSession();

                session.setAttribute("authenticatedUser", username.trim());

                // FLAW 2B: Session timeout disabled
                session.setMaxInactiveInterval(-1);

                response.sendRedirect(
                    request.getContextPath() + "/dashboard.jsp"
                );

            } else {
                response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid username or password."
                );
            }

        } catch (SQLException e) {
            getServletContext().log("Database login error", e);

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to process login."
            );
        }
    }

    private boolean authenticate(String username, String password)
            throws SQLException {

        String sql = "SELECT username FROM users " +
                     "WHERE username = ? AND password = ?";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static String getUsername(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (String) session.getAttribute("authenticatedUser");
    }
}
