package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import data.UserData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// Login for CITIZEN and ADMIN. Staff use StaffLoginServlet.
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = ValidationHelper.clean(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        String role = ValidationHelper.clean(request.getParameter("role")).toUpperCase();

        if (!ValidationHelper.isValidEmail(email) || password == null || password.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Enter email and password");
            return;
        }
        if (!role.equals("CITIZEN") && !role.equals("ADMIN")) {
            JsonHelper.sendMessage(response, 400, false, "Invalid role");
            return;
        }

        UserData input = new UserData();
        input.setEmail(email);
        input.setPassword(password);
        input.setRole(role);

        UserData user = service.loginUser(input);

        if (user == null) {
            JsonHelper.sendMessage(response, 401, false, "Invalid email or password");
            return;
        }

        // remove any old session, then start a fresh one
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("email", user.getEmail());
        session.setAttribute("fullName", user.getFullName());
        session.setAttribute("role", user.getRole());

        if (role.equals("CITIZEN")) {
            int citizenId = service.getCitizenIdByUserId(user.getUserId());
            session.setAttribute("citizenId", citizenId);
        }

        JsonHelper.send(response, 200, "{\"success\":true,\"message\":\"Login successful\",\"role\":"
            + JsonHelper.quote(user.getRole()) + ",\"name\":" + JsonHelper.quote(user.getFullName()) + "}");
    }
}
