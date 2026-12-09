import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/updateGrade")
public class GradeUpdateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(GradeUpdateServlet.class.getName());

    private String sanitizeForLog(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\r", "")
                    .replace("\n", "")
                    .replace("\t", " ");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain;charset=UTF-8");

        String studentId = request.getParameter("studentId");
        String courseCode = request.getParameter("courseCode");
        String gradeStr = request.getParameter("grade");
        String remarks = request.getParameter("remarks");

        try {
            double grade = Double.parseDouble(gradeStr);

            if (grade < 0 || grade > 100) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid grade."
                );
                return;
            }

            // Prevent CRLF log forging
            LOGGER.info("Grade update requested: Student="
                    + sanitizeForLog(studentId)
                    + " Course=" + sanitizeForLog(courseCode)
                    + " Grade=" + grade);

            String sql = "UPDATE grades SET grade = ?, remarks = ? "
                    + "WHERE student_id = ? AND course_code = ?";

            try (Connection conn = DBConnector.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setDouble(1, grade);
                ps.setString(2, remarks);
                ps.setString(3, studentId);
                ps.setString(4, courseCode);

                int rowsUpdated = ps.executeUpdate();

                if (rowsUpdated > 0) {
                    LOGGER.info("Grade update successful.");
                    response.getWriter().println(
                        "Grade updated successfully."
                    );
                } else {
                    response.getWriter().println(
                        "No matching student record found."
                    );
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid grade format."
            );

        } catch (SQLException e) {

            // Full exception is recorded only in server logs
            LOGGER.log(Level.SEVERE,
                    "Database error during grade update.", e);

            // Do not expose stack trace to the browser
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to update grade at this time."
            );
        }
    }
}
