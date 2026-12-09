
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/analytics/grades")
public class AnalyticsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Pattern COURSE_CODE =
            Pattern.compile("^[A-Za-z0-9]{1,20}$");

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        String courseCode = req.getParameter("course_code");

        // Input validation
        if (courseCode == null ||
                !COURSE_CODE.matcher(courseCode.trim()).matches()) {

            resp.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid course_code"
            );
            return;
        }

        courseCode = courseCode.trim();

        resp.setContentType("text/plain;charset=UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");

        String sql = "SELECT student_id, course_code, grade, remarks " +
                     "FROM grades WHERE course_code = ?";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Parameterized query prevents SQL injection
            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery();
                 PrintWriter out = resp.getWriter()) {

                out.println("Student ID | Course Code | Grade | Remarks");

                while (rs.next()) {
                    out.println(
                        rs.getString("student_id") + " | " +
                        rs.getString("course_code") + " | " +
                        rs.getBigDecimal("grade") + " | " +
                        rs.getString("remarks")
                    );
                }
            }

        } catch (SQLException e) {

            getServletContext().log(
                "Grade analytics query failed.", e
            );

            resp.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to process analytics request."
            );
        }
    }
}
