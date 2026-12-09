import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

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

    // Illustrative authentication placeholder
    private boolean authenticate(String username, String password) {
        // Replace with the application's actual authentication logic
        return false;
    }
}
