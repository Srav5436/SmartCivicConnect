package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import data.ComplaintData;
import data.HistoryData;
import data.ImageData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// GET /trackComplaint?code=SCC1001
// Returns complaint details + history + images.
// A citizen sees only his own complaints, staff only complaints of the department, admin all.
@WebServlet("/trackComplaint")
public class TrackComplaintServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireLogin(request, response)) {
            return;
        }

        String code = ValidationHelper.clean(request.getParameter("code")).toUpperCase();
        if (code.length() == 0 || code.length() > 20) {
            JsonHelper.sendMessage(response, 400, false, "Enter a complaint ID");
            return;
        }

        ComplaintData complaint = service.trackComplaint(code);

        // same message for "not found" and "not yours", so nobody can guess other complaint codes
        if (complaint == null) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
            return;
        }

        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("role");
        boolean allowed = false;

        if (role.equals("ADMIN")) {
            allowed = true;
        } else if (role.equals("CITIZEN")) {
            int citizenId = (Integer) session.getAttribute("citizenId");
            allowed = (complaint.getCitizenId() == citizenId);
        } else if (role.equals("STAFF")) {
            int departmentId = (Integer) session.getAttribute("departmentId");
            allowed = (complaint.getDepartmentId() == departmentId);
        }

        if (!allowed) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
            return;
        }

        ArrayList<HistoryData> history = service.getComplaintHistory(complaint.getComplaintId());
        ArrayList<ImageData> images = service.getComplaintImages(complaint.getComplaintId());

        String json = "{\"success\":true"
            + ",\"complaint\":" + JsonHelper.complaintToJson(complaint)
            + ",\"history\":" + JsonHelper.historyListToJson(history)
            + ",\"images\":" + JsonHelper.imageListToJson(images)
            + "}";

        JsonHelper.send(response, 200, json);
    }
}
