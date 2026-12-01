package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.LocationData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// gives the list of areas for the "Area" drop-down on the Submit Complaint page
@WebServlet("/locations")
public class LocationServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "CITIZEN")) {
            return;
        }

        ArrayList<LocationData> list = service.getAllLocations();

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"locations\":[");
        for (int i = 0; i < list.size(); i++) {
            LocationData loc = list.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"locationId\":").append(loc.getLocationId());
            json.append(",\"areaName\":").append(JsonHelper.quote(loc.getAreaName()));
            json.append(",\"city\":").append(JsonHelper.quote(loc.getCity()));
            json.append(",\"state\":").append(JsonHelper.quote(loc.getState()));
            json.append(",\"pincode\":").append(JsonHelper.quote(loc.getPincode())).append("}");
        }
        json.append("]}");

        JsonHelper.send(response, 200, json.toString());
    }
}
