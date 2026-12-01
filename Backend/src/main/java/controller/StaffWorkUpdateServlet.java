package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import design.ProjectDesign;
import service.ProjectImplementationService;

// Staff updates work status, adds remarks and (optionally) a work progress image
@WebServlet("/staffWorkUpdate")
@MultipartConfig(maxFileSize = 2097152, maxRequestSize = 3145728)
public class StaffWorkUpdateServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "STAFF")) {
            return;
        }

        String code = ValidationHelper.clean(request.getParameter("complaintCode")).toUpperCase();
        String status = ValidationHelper.clean(request.getParameter("status")).toUpperCase();
        String remarks = ValidationHelper.clean(request.getParameter("remarks"));

        if (code.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Complaint ID is required");
            return;
        }
        // staff can only move work to IN_PROGRESS or RESOLVED
        if (!status.equals("IN_PROGRESS") && !status.equals("RESOLVED")) {
            JsonHelper.sendMessage(response, 400, false, "Select In Progress or Resolved");
            return;
        }
        if (remarks.length() < 5 || remarks.length() > 500) {
            JsonHelper.sendMessage(response, 400, false, "Work description must have 5 to 500 characters");
            return;
        }

        Part imagePart = null;
        try {
            imagePart = request.getPart("image");
        } catch (IllegalStateException e) {
            JsonHelper.sendMessage(response, 400, false, "Image size must be less than 2 MB");
            return;
        }

        boolean hasImage = ImageUploadHelper.hasFile(imagePart);
        if (hasImage) {
            String imageError = ImageUploadHelper.validateImage(imagePart);
            if (imageError.length() > 0) {
                JsonHelper.sendMessage(response, 400, false, imageError);
                return;
            }
        }

        HttpSession session = request.getSession(false);
        int staffUserId = (Integer) session.getAttribute("userId");
        int departmentId = (Integer) session.getAttribute("departmentId");

        String fileName = null;
        if (hasImage) {
            fileName = ImageUploadHelper.saveImage(imagePart);
        }

        int result = service.staffUpdateWork(code, status, remarks, staffUserId, departmentId, fileName);

        // if the update failed, remove the image that was just saved
        if (result != 1 && fileName != null) {
            ImageUploadHelper.deleteImage(fileName);
        }

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Work update saved");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
        } else if (result == -2) {
            JsonHelper.sendMessage(response, 403, false, "This complaint belongs to another department");
        } else if (result == -3) {
            JsonHelper.sendMessage(response, 409, false, "This complaint is already closed");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not save the work update");
        }
    }
}
