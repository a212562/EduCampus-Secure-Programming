import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class SessionManager extends HttpServlet {

    private static final int SESSION_TIMEOUT = 900; // 15 minutes

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Authenticate user
        if (!authenticate(username, password)) {
            response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Invalid username or password"
            );
            return;
        }

        // Create or retrieve the existing session
        HttpSession session = request.getSession(true);

        // FIX 1: Regenerate session ID after successful login
        request.changeSessionId();

        // Store authenticated user information
        session.setAttribute("authenticatedUser", username);

        // FIX 2: Set idle session timeout to 15 minutes
        session.setMaxInactiveInterval(SESSION_TIMEOUT);

        // Redirect user after successful login
        response.sendRedirect(
            request.getContextPath() + "/dashboard"
        );
    }

    // Illustrative authentication placeholder
    private boolean authenticate(String username, String password) {
        // Replace with the application's actual authentication logic
        return false;
    }
}
