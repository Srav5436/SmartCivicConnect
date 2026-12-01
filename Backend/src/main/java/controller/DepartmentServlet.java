package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.DepartmentData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// GET  /departments  -> list of departments (admin)
// POST /departments  -> add a department (admin)
@WebServlet("/departments")
public class DepartmentServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        ArrayList<DepartmentData> list = service.getAllDepartments();

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"departments\":[");
        for (int i = 0; i < list.size(); i++) {
            DepartmentData d = list.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"departmentId\":").append(d.getDepartmentId());
            json.append(",\"departmentName\":").append(JsonHelper.quote(d.getDepartmentName()));
            json.append(",\"description\":").append(JsonHelper.quote(d.getDescription())).append("}");
        }
        json.append("]}");

        JsonHelper.send(response, 200, json.toString());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        String name = ValidationHelper.clean(request.getParameter("departmentName"));
        String description = ValidationHelper.clean(request.getParameter("description"));

        if (name.length() < 3 || name.length() > 100) {
            JsonHelper.sendMessage(response, 400, false, "Department name must have 3 to 100 characters");
            return;
        }
        if (description.length() > 255) {
            JsonHelper.sendMessage(response, 400, false, "Description is too long");
            return;
        }

        DepartmentData department = new DepartmentData();
        department.setDepartmentName(name);
        department.setDescription(description);

        int result = service.addDepartment(department);

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Department added");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 409, false, "This department already exists");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not add department");
        }
    }
}
