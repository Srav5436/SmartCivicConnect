package controller;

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

/**
 * CORS: lets the frontend (VS Code Live Server, port 5500) call this backend (Tomcat, port 8082).
 * The exact origin is sent back (never "*") because we also allow cookies (the login session).
 */
@WebFilter("/*")
public class CorsFilter implements Filter {

    public void init(FilterConfig filterConfig) throws ServletException {
    }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // so that Telugu / Hindi or any other text in form fields is read correctly
        request.setCharacterEncoding("UTF-8");

        String origin = request.getHeader("Origin");

        if (origin != null
        && (origin.equals("http://localhost:5500")
        || origin.equals("http://127.0.0.1:5500")
        || origin.equals("https://smartcivicconnect-1rnz.onrender.com"))) { {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Content-Type");
            response.addHeader("Vary", "Origin");
        }

        // the browser sends OPTIONS first (preflight). Answer it and stop here.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(req, res);
    }

    public void destroy() {
    }
}
