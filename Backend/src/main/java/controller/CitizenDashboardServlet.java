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

@WebServlet("/citizenDashboard")
public class CitizenDashboardServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "CITIZEN")) {
            return;
        }

        HttpSession session = request.getSession(false);
        int citizenId = (Integer) session.getAttribute("citizenId");
        String name = (String) session.getAttribute("fullName");

        ArrayList<ComplaintData> list = service.getComplaintsByCitizen(citizenId);

        // count by status with a normal loop
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;
        for (int i = 0; i < list.size(); i++) {
            String status = list.get(i).getStatus();
            if (status.equals("PENDING") || status.equals("ASSIGNED")) {
                pending++;
            } else if (status.equals("IN_PROGRESS")) {
                inProgress++;
            } else if (status.equals("RESOLVED")) {
                resolved++;
            }
        }

        String json = "{\"success\":true"
            + ",\"name\":" + JsonHelper.quote(name)
            + ",\"total\":" + list.size()
            + ",\"pending\":" + pending
            + ",\"inProgress\":" + inProgress
            + ",\"resolved\":" + resolved
            + ",\"complaints\":" + JsonHelper.complaintListToJson(list)
            + "}";

        JsonHelper.send(response, 200, json);
    }
}
