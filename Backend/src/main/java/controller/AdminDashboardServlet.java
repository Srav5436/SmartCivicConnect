package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import design.ProjectDesign;
import service.ProjectImplementationService;

@WebServlet("/adminDashboard")
public class AdminDashboardServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        String json = "{\"success\":true"
            + ",\"total\":" + service.countComplaints("ALL")
            + ",\"pending\":" + service.countComplaints("PENDING")
            + ",\"assigned\":" + service.countComplaints("ASSIGNED")
            + ",\"inProgress\":" + service.countComplaints("IN_PROGRESS")
            + ",\"resolved\":" + service.countComplaints("RESOLVED")
            + ",\"citizens\":" + service.countCitizens()
            + ",\"staff\":" + service.countStaff()
            + ",\"departments\":" + service.countDepartments()
            + "}";

        JsonHelper.send(response, 200, json);
    }
}
