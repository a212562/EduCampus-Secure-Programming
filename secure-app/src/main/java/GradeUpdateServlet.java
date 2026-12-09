import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/updateGrade")
public class GradeUpdateServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(GradeUpdateServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentId = request.getParameter("studentId");
        String courseCode = request.getParameter("courseCode");
        String gradeStr = request.getParameter("grade");
        String remarks = request.getParameter("remarks");

        try {
            double grade = Double.parseDouble(gradeStr);

            // FLAW 4B: Unsanitized user input written directly to audit log (CRLF Log Forging)
            LOGGER.info("Grade updated for Student=" + studentId
                    + " Course=" + courseCode
                    + " Grade=" + grade
                    + " Remarks=" + remarks);

            try (Connection conn = DBConnector.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE grades SET grade = ?, remarks = ? "
                         + "WHERE student_id = ? AND course_code = ?")) {

                ps.setDouble(1, grade);
                ps.setString(2, remarks);
                ps.setString(3, studentId);
                ps.setString(4, courseCode);

                int rowsUpdated = ps.executeUpdate();

                LOGGER.info("Rows updated: " + rowsUpdated);

                if (rowsUpdated > 0) {
                    LOGGER.info("Grade successfully updated for Student=" + studentId);

                    response.getWriter().println(
                            "Grade updated successfully.");
                } else {
                    LOGGER.warning("No matching student record found.");

                    response.getWriter().println(
                            "No matching student record found.");
                }
            }

        } catch (Exception e) {
            // FLAW 4A: Raw stack trace exposed directly in HTTP response
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            PrintWriter out = response.getWriter();
            e.printStackTrace(out);
        }
    }
}
