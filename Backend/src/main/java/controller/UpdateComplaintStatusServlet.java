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

// Admin changes the status of a complaint and adds remarks
@WebServlet("/updateComplaintStatus")
public class UpdateComplaintStatusServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        String code = ValidationHelper.clean(request.getParameter("complaintCode")).toUpperCase();
        String status = ValidationHelper.clean(request.getParameter("status")).toUpperCase();
        String remarks = ValidationHelper.clean(request.getParameter("remarks"));

        if (code.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Complaint ID is required");
            return;
        }
        boolean validStatus = status.equals("PENDING") || status.equals("IN_PROGRESS")
            || status.equals("RESOLVED") || status.equals("REJECTED");
        if (!validStatus) {
            JsonHelper.sendMessage(response, 400, false, "Select a valid status");
            return;
        }
        if (remarks.length() < 3 || remarks.length() > 500) {
            JsonHelper.sendMessage(response, 400, false, "Remarks must have 3 to 500 characters");
            return;
        }

        HttpSession session = request.getSession(false);
        int adminUserId = (Integer) session.getAttribute("userId");

        int result = service.updateComplaintStatus(code, status, remarks, adminUserId);

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Status updated");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not update the status");
        }
    }
}
