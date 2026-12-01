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
import design.ProjectDesign;
import service.ProjectImplementationService;

// Staff dashboard: only complaints whose LATEST assignment is the staff member's department
@WebServlet("/staffDashboard")
public class StaffDashboardServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "STAFF")) {
            return;
        }

        HttpSession session = request.getSession(false);
        int departmentId = (Integer) session.getAttribute("departmentId");
        String departmentName = (String) session.getAttribute("departmentName");
        String name = (String) session.getAttribute("fullName");

        ArrayList<ComplaintData> list = service.getComplaintsByDepartment(departmentId);

        int assigned = 0;
        int inProgress = 0;
        int resolved = 0;
        for (int i = 0; i < list.size(); i++) {
            String status = list.get(i).getStatus();
            if (status.equals("ASSIGNED")) {
                assigned++;
            } else if (status.equals("IN_PROGRESS")) {
                inProgress++;
            } else if (status.equals("RESOLVED")) {
                resolved++;
            }
        }

        String json = "{\"success\":true"
            + ",\"name\":" + JsonHelper.quote(name)
            + ",\"departmentName\":" + JsonHelper.quote(departmentName)
            + ",\"total\":" + list.size()
            + ",\"assigned\":" + assigned
            + ",\"inProgress\":" + inProgress
            + ",\"resolved\":" + resolved
            + ",\"complaints\":" + JsonHelper.complaintListToJson(list)
            + "}";

        JsonHelper.send(response, 200, json);
    }
}
