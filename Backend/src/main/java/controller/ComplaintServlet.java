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

import data.ComplaintData;
import data.ImageData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// Citizen submits a complaint (form data + optional image)
@WebServlet("/complaint")
@MultipartConfig(maxFileSize = 2097152, maxRequestSize = 3145728)
public class ComplaintServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    private static final String[] CATEGORIES = { "Pothole", "Street Light", "Water Leakage", "Garbage",
            "Drainage", "Power Cut", "Other" };

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "CITIZEN")) {
            return;
        }

        String category = ValidationHelper.clean(request.getParameter("category"));
        String description = ValidationHelper.clean(request.getParameter("description"));
        int locationId = ValidationHelper.toInt(request.getParameter("locationId"));
        String landmark = ValidationHelper.clean(request.getParameter("landmark"));
        String priority = ValidationHelper.clean(request.getParameter("priority")).toUpperCase();

        // validation
        boolean validCategory = false;
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) {
                validCategory = true;
            }
        }
        if (!validCategory) {
            JsonHelper.sendMessage(response, 400, false, "Select a valid category");
            return;
        }
        if (description.length() < 15 || description.length() > 2000) {
            JsonHelper.sendMessage(response, 400, false, "Description must have 15 to 2000 characters");
            return;
        }
        if (locationId <= 0) {
            JsonHelper.sendMessage(response, 400, false, "Select an area");
            return;
        }
        if (landmark.length() > 150) {
            JsonHelper.sendMessage(response, 400, false, "Landmark is too long");
            return;
        }
        if (!priority.equals("LOW") && !priority.equals("MEDIUM") && !priority.equals("HIGH")) {
            JsonHelper.sendMessage(response, 400, false, "Select a valid priority");
            return;
        }

        // image (optional)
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

        // save the complaint
        HttpSession session = request.getSession(false);
        String email = (String) session.getAttribute("email");
        int userId = (Integer) session.getAttribute("userId");

        ComplaintData complaint = new ComplaintData();
        complaint.setCategory(category);
        complaint.setDescription(description);
        complaint.setLocationId(locationId);
        complaint.setLandmark(landmark);
        complaint.setPriority(priority);

        int complaintId = service.submitComplaint(complaint, email);

        if (complaintId == 0) {
            JsonHelper.sendMessage(response, 500, false, "Could not save the complaint. Please check the area and try again");
            return;
        }

        // save the image file and its database record
        if (hasImage) {
            String fileName = ImageUploadHelper.saveImage(imagePart);

            ImageData image = new ImageData();
            image.setComplaintId(complaintId);
            image.setImagePath(fileName);
            image.setImageType("COMPLAINT");
            image.setUploadedBy(userId);

            int saved = service.saveImage(image);
            if (saved != 1) {
                ImageUploadHelper.deleteImage(fileName);
            }
        }

        JsonHelper.send(response, 200, "{\"success\":true,\"message\":\"Complaint submitted\",\"complaintCode\":"
            + JsonHelper.quote(complaint.getComplaintCode()) + "}");
    }
}
