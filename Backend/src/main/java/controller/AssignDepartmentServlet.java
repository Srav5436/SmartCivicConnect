package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import design.ProjectDesign;
import service.ProjectImplementationService;

// Admin assigns (or re-assigns) a complaint to a department
@WebServlet("/assignDepartment")
public class AssignDepartmentServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        String code = ValidationHelper.clean(request.getParameter("complaintCode")).toUpperCase();
        int departmentId = ValidationHelper.toInt(request.getParameter("departmentId"));
        String remarks = ValidationHelper.clean(request.getParameter("remarks"));

        if (code.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Complaint ID is required");
            return;
        }
        if (departmentId <= 0) {
            JsonHelper.sendMessage(response, 400, false, "Select a department");
            return;
        }
        if (remarks.length() > 200) {
            JsonHelper.sendMessage(response, 400, false, "Remarks are too long (maximum 200 characters)");
            return;
        }

        HttpSession session = request.getSession(false);
        int adminUserId = (Integer) session.getAttribute("userId");

        int result = service.assignComplaint(code, departmentId, adminUserId, remarks);

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Complaint assigned");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
        } else if (result == -2) {
            JsonHelper.sendMessage(response, 409, false, "Resolved or rejected complaints cannot be assigned");
        } else if (result == -3) {
            JsonHelper.sendMessage(response, 409, false, "Already assigned to this department");
        } else if (result == -4) {
            JsonHelper.sendMessage(response, 400, false, "Department not found");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not assign the complaint");
        }
    }
}
