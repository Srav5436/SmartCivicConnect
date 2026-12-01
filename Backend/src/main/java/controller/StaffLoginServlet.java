package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import data.StaffData;
import data.UserData;
import design.ProjectDesign;
import service.ProjectImplementationService;

@WebServlet("/staffLogin")
public class StaffLoginServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = ValidationHelper.clean(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");

        if (!ValidationHelper.isValidEmail(email) || password == null || password.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Enter email and password");
            return;
        }

        UserData input = new UserData();
        input.setEmail(email);
        input.setPassword(password);
        input.setRole("STAFF");

        UserData user = service.loginUser(input);

        if (user == null) {
            JsonHelper.sendMessage(response, 401, false, "Invalid email or password");
            return;
        }

        // a staff member must belong to a department
        StaffData staff = service.getStaffByUserId(user.getUserId());
        if (staff == null) {
            JsonHelper.sendMessage(response, 403, false, "This staff account has no department");
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("email", user.getEmail());
        session.setAttribute("fullName", user.getFullName());
        session.setAttribute("role", "STAFF");
        session.setAttribute("staffId", staff.getStaffId());
        session.setAttribute("departmentId", staff.getDepartmentId());
        session.setAttribute("departmentName", staff.getDepartmentName());

        JsonHelper.send(response, 200, "{\"success\":true,\"message\":\"Login successful\",\"role\":\"STAFF\",\"name\":"
            + JsonHelper.quote(user.getFullName()) + "}");
    }
}
