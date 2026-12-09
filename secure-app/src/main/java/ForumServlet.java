package my.edu.educampus.forum;

import my.edu.educampus.auth.SessionManager;
import my.edu.educampus.db.DBConnector;
import org.owasp.encoder.Encode;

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
import java.util.regex.Pattern;

/**
 * Discussion forum - SECURE version.
 *
 * FLAW 1 FIX (Stored XSS), defence in depth:
 *  1. Input validation: length limit + character whitelist ('<' and '>' are rejected).
 *  2. Context-aware output encoding: every dynamic value is passed through Encode.forHtml()
 *     (this is the PRIMARY defence, and it also neutralises malicious rows already in the DB).
 *  3. Content-Security-Policy + X-Content-Type-Options headers as a safety net.
 */
@WebServlet({"/forum", "/forum/post"})
public class ForumServlet extends HttpServlet {

    private static final int MAX_COMMENT_LENGTH = 500;

    /** Whitelist: letters, digits, whitespace and a small set of safe punctuation. */
    private static final Pattern COMMENT_WHITELIST =
            Pattern.compile("^[\\p{L}\\p{N}\\s.,!?'\"():;@#%&/+=_-]+$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = SessionManager.getUsername(req);
        if (username == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        addSecurityHeaders(resp);
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>EduCampus Forum</title></head><body>");
        out.println("<h2>EduCampus Forum</h2>");
        out.println("<p>Logged in as: " + Encode.forHtml(username) + " | <a href='"
                + Encode.forHtmlAttribute(req.getContextPath()) + "/index.html'>Home</a></p>");
        out.println("<form method='post' action='" + Encode.forHtmlAttribute(req.getContextPath()) + "/forum/post'>");
        out.println("<textarea name='comment' rows='4' cols='60' maxlength='" + MAX_COMMENT_LENGTH + "'></textarea><br>");
        out.println("<button type='submit'>Post comment</button>");
        out.println("</form><hr>");

        try (Connection conn = DBConnector.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT author, content FROM posts ORDER BY id DESC")) {
            while (rs.next()) {
                // FIXED: HTML-encode all stored values before writing them into the page
                out.println("<div class='post'><b>" + Encode.forHtml(rs.getString("author")) + "</b>: "
                        + Encode.forHtml(rs.getString("content")) + "</div><br>");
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

        String comment = req.getParameter("comment");
        if (comment == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing comment");
            return;
        }

        // FIXED: server-side input validation (length + whitelist)
        comment = comment.trim();
        if (comment.isEmpty()
                || comment.length() > MAX_COMMENT_LENGTH
                || !COMMENT_WHITELIST.matcher(comment).matches()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid comment. Use letters, numbers and basic punctuation only (max 500 characters).");
            return;
        }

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

    private void addSecurityHeaders(HttpServletResponse resp) {
        resp.setHeader("Content-Security-Policy",
                "default-src 'self'; script-src 'self'; object-src 'none'; frame-ancestors 'none'");
        resp.setHeader("X-Content-Type-Options", "nosniff");
    }
}
