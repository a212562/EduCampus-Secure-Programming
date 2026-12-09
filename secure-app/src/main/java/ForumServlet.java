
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
import javax.servlet.http.HttpSession;

import org.owasp.encoder.Encode;

@WebServlet({"/forum", "/forum/post"})
public class ForumServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int MAX_COMMENT_LENGTH = 500;

    private static final Pattern COMMENT_WHITELIST =
            Pattern.compile("^[\\p{L}\\p{N}\\s.,!?()'\";:@#%&/+=_-]+$");

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("authenticatedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }

        String username =
                (String) session.getAttribute("authenticatedUser");

        addSecurityHeaders(resp);

        resp.setContentType("text/html;charset=UTF-8");

        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'>");
        out.println("<title>EduCampus Forum</title></head><body>");

        out.println("<h2>EduCampus Forum</h2>");

        out.println("<p>Logged in as: "
                + Encode.forHtml(username) + "</p>");

        out.println("<form method='post' action='"
                + Encode.forHtmlAttribute(req.getContextPath())
                + "/forum/post'>");

        out.println("<textarea name='comment' rows='4' cols='60' "
                + "maxlength='" + MAX_COMMENT_LENGTH + "' required></textarea><br>");

        out.println("<button type='submit'>Post comment</button>");
        out.println("</form><hr>");

        String sql =
                "SELECT author, content FROM posts ORDER BY id DESC";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                out.println("<div class='post'><b>"
                        + Encode.forHtml(rs.getString("author"))
                        + "</b>: "
                        + Encode.forHtml(rs.getString("content"))
                        + "</div><br>");
            }

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to load forum posts.", e);

            out.println("<p>Could not load posts.</p>");
        }

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);

        if (session == null ||
                session.getAttribute("authenticatedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }

        String username =
                (String) session.getAttribute("authenticatedUser");

        String comment = req.getParameter("comment");

        if (comment == null) {
            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Missing comment");
            return;
        }

        comment = comment.trim();

        if (comment.isEmpty()
                || comment.length() > MAX_COMMENT_LENGTH
                || !COMMENT_WHITELIST.matcher(comment).matches()) {

            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid comment. Use letters, numbers and basic punctuation only (max 500 characters).");
            return;
        }

        String sql =
                "INSERT INTO posts(author, content) VALUES (?, ?)";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, comment);

            ps.executeUpdate();

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to save forum post.", e);

            resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Could not save comment");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/forum");
    }

    private void addSecurityHeaders(HttpServletResponse resp) {

        resp.setHeader(
                "Content-Security-Policy",
                "default-src 'self'; script-src 'self'; "
                + "object-src 'none'; frame-ancestors 'none'");

        resp.setHeader(
                "X-Content-Type-Options",
                "nosniff");
    }
}
