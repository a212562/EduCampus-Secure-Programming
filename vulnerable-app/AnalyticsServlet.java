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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Grade analytics.
 *
 * FLAW 5 (C4) SQL Injection: course_id is concatenated directly into the SQL string.
 * Output columns: id | student | course | grade
 */
@WebServlet("/analytics/grades")
public class AnalyticsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (SessionManager.getUsername(req) == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String courseId = req.getParameter("course_id");
        if (courseId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "course_id is required");
            return;
        }

        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String sql = "SELECT * FROM grades WHERE course = " + courseId;   // VULNERABLE: string concatenation

        try (Connection conn = DBConnector.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            out.println("id | student | course | grade");
            while (rs.next()) {
                out.println(rs.getString(1) + " | " + rs.getString(2) + " | "
                        + rs.getString(3) + " | " + rs.getString(4));
            }
        } catch (SQLException e) {
            System.err.println("[EduCampus] Analytics query failed: " + e.getMessage());
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("Query error");
        }
    }
}
