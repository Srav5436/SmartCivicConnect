package controller;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Checks the HttpSession on the server. The role sent by the browser is never trusted.
 *
 * Session attributes saved at login:
 *   userId, email, fullName, role
 *   citizenId                          (citizens only)
 *   staffId, departmentId, departmentName   (staff only)
 */
public class SessionHelper {

    // true when somebody is logged in (any role). Otherwise sends 401 and returns false.
    public static boolean requireLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            JsonHelper.sendUnauthorized(response, HttpServletResponse.SC_UNAUTHORIZED, "Please login first");
            return false;
        }
        return true;
    }

    // true when the logged-in user has exactly this role (CITIZEN, ADMIN or STAFF)
    public static boolean requireRole(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {
        if (!requireLogin(request, response)) {
            return false;
        }

        HttpSession session = request.getSession(false);
        String sessionRole = (String) session.getAttribute("role");

        if (sessionRole == null || !sessionRole.equals(role)) {
            JsonHelper.sendUnauthorized(response, HttpServletResponse.SC_FORBIDDEN,
                "You are not allowed to use this page");
            return false;
        }
        return true;
    }
}
