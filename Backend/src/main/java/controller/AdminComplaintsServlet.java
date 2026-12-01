package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.ComplaintData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// GET /adminComplaints?status=ALL  (or PENDING, ASSIGNED, IN_PROGRESS, RESOLVED, REJECTED)
@WebServlet("/adminComplaints")
public class AdminComplaintsServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        String status = ValidationHelper.clean(request.getParameter("status")).toUpperCase();
        if (status.length() == 0) {
            status = "ALL";
        }

        boolean validStatus = status.equals("ALL") || status.equals("PENDING") || status.equals("ASSIGNED")
            || status.equals("IN_PROGRESS") || status.equals("RESOLVED") || status.equals("REJECTED");
        if (!validStatus) {
            JsonHelper.sendMessage(response, 400, false, "Invalid status");
            return;
        }

        ArrayList<ComplaintData> list = service.getAllComplaints(status);

        JsonHelper.send(response, 200,
            "{\"success\":true,\"complaints\":" + JsonHelper.complaintListToJson(list) + "}");
    }
}
