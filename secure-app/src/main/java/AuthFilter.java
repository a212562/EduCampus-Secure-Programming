
import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig)
            throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        String path = httpRequest.getRequestURI()
                .substring(httpRequest.getContextPath().length());

        // Allow login page and login processing
        boolean isLoginPage = path.equals("/")
                || path.equals("/index.jsp")
                || path.equals("/login");

        if (isLoginPage) {
            chain.doFilter(request, response);
            return;
        }

        // Check authenticated session
        HttpSession session = httpRequest.getSession(false);

        boolean loggedIn = session != null
                && session.getAttribute("authenticatedUser") != null;

        if (loggedIn) {

            // Prevent browser from caching protected pages
            httpResponse.setHeader(
                "Cache-Control",
                "no-cache, no-store, must-revalidate"
            );
            httpResponse.setHeader("Pragma", "no-cache");
            httpResponse.setDateHeader("Expires", 0);

            chain.doFilter(request, response);

        } else {

            httpResponse.sendRedirect(
                httpRequest.getContextPath() + "/index.jsp"
            );
        }
    }

    @Override
    public void destroy() {
    }
}
