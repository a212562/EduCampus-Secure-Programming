package my.edu.educampus.forum;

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
import java.sql.Statement;

/**
 * Discussion forum.
 *
 * FLAW 1 (C5) Stored XSS: the comment is stored without input validation and
 * written into the HTML page without output encoding.
 */
@WebServlet({"/forum", "/forum/post"})
public class ForumServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = SessionManager.getUsername(req);
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>EduCampus Forum</title></head><body>");
        out.println("<h2>EduCampus Forum</h2>");
        out.println("<p>Logged in as: " + username + " | <a href='" + req.getContextPath() + "/index.html'>Home</a></p>");
        out.println("<form method='post' action='" + req.getContextPath() + "/forum/post'>");
        out.println("<textarea name='comment' rows='4' cols='60'></textarea><br>");
        out.println("<button type='submit'>Post comment</button>");
        out.println("</form><hr>");

        try (Connection conn = DBConnector.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT author, content FROM posts ORDER BY id DESC")) {
            while (rs.next()) {
                // VULNERABLE: stored content is written to HTML without output encoding
                out.println("<div class='post'><b>" + rs.getString("author") + "</b>: "
                        + rs.getString("content") + "</div><br>");
            }
        } catch (SQLException e) {
            out.println("<p>Could not load posts.</p>");
        }
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String username = SessionManager.getUsername(req);
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String comment = req.getParameter("comment");   // VULNERABLE: no whitelist / length / type validation
        if (comment == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing comment");
            return;
        }

        // Parameterised on purpose: the only flaw in this module is XSS.
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO posts(author, content) VALUES (?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, comment);
            ps.executeUpdate();
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not save comment");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/forum");
    }
}
