package my.edu.educampus.analytics;

import my.edu.educampus.auth.SessionManager;
import my.edu.educampus.db.DBConnector;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Grade analytics - SECURE version.
 *
 * FLAW 5 FIX (SQL Injection):
 *  1. Input validation: course_id must be 1-9 digits, then parsed to int.
 *  2. PreparedStatement with a bound parameter: user input is never part of the SQL text.
 *  3. Explicit column list instead of SELECT *, and a generic error message (no DB details leaked).
 */
@WebServlet("/analytics/grades")
public class AnalyticsServlet extends HttpServlet {

    private static final Pattern COURSE_ID = Pattern.compile("^[0-9]{1,9}$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (SessionManager.getUsername(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // FIXED (1): whitelist validation, then type conversion
        String raw = req.getParameter("course_id");
        if (raw == null || !COURSE_ID.matcher(raw.trim()).matches()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid course_id");
            return;
        }
        int courseId = Integer.parseInt(raw.trim());

        resp.setContentType("text/plain;charset=UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        PrintWriter out = resp.getWriter();

        // FIXED (2): parameterised query - the value is bound, never concatenated
        String sql = "SELECT id, student, course, grade FROM grades WHERE course = ?";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                out.println("id | student | course | grade");
                while (rs.next()) {
                    out.println(rs.getInt("id") + " | " + rs.getString("student") + " | "
                            + rs.getInt("course") + " | " + rs.getString("grade"));
                }
            }
        } catch (SQLException e) {
            // FIXED (3): details stay on the server, the client gets a generic message
            System.err.println("[EduCampus-SECURE] Analytics query failed: " + e.getMessage());
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("Unable to process request");
        }
    }
}
