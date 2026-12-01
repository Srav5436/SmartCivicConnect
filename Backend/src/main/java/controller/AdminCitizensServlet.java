package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.CitizenData;
import design.ProjectDesign;
import service.ProjectImplementationService;

@WebServlet("/adminCitizens")
public class AdminCitizensServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        ArrayList<CitizenData> list = service.getAllCitizens();

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"citizens\":[");
        for (int i = 0; i < list.size(); i++) {
            CitizenData c = list.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"citizenId\":").append(c.getCitizenId());
            json.append(",\"fullName\":").append(JsonHelper.quote(c.getFullName()));
            json.append(",\"email\":").append(JsonHelper.quote(c.getEmail()));
            json.append(",\"phone\":").append(JsonHelper.quote(c.getPhone()));
            json.append(",\"address\":").append(JsonHelper.quote(c.getAddress())).append("}");
        }
        json.append("]}");

        JsonHelper.send(response, 200, json.toString());
    }
}
