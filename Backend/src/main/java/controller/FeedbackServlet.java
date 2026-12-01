package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import data.FeedbackData;
import design.ProjectDesign;
import service.ProjectImplementationService;

// POST /feedback : citizen gives feedback for a resolved complaint
// GET  /feedback : admin views all feedback
@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "CITIZEN")) {
            return;
        }

        String code = ValidationHelper.clean(request.getParameter("complaintCode")).toUpperCase();
        int rating = ValidationHelper.toInt(request.getParameter("rating"));
        String comments = ValidationHelper.clean(request.getParameter("comments"));

        if (code.length() == 0) {
            JsonHelper.sendMessage(response, 400, false, "Select a complaint");
            return;
        }
        if (rating < 1 || rating > 5) {
            JsonHelper.sendMessage(response, 400, false, "Rating must be between 1 and 5");
            return;
        }
        if (comments.length() > 500) {
            JsonHelper.sendMessage(response, 400, false, "Comments are too long (maximum 500 characters)");
            return;
        }

        HttpSession session = request.getSession(false);
        int citizenId = (Integer) session.getAttribute("citizenId");

        FeedbackData feedback = new FeedbackData();
        feedback.setComplaintCode(code);
        feedback.setCitizenId(citizenId);
        feedback.setRating(rating);
        feedback.setComments(comments);

        int result = service.submitFeedback(feedback);

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Feedback saved");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 404, false, "Complaint not found");
        } else if (result == -2) {
            JsonHelper.sendMessage(response, 409, false, "You can give feedback only after the complaint is resolved");
        } else if (result == -3) {
            JsonHelper.sendMessage(response, 409, false, "Feedback is already given for this complaint");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not save feedback");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireRole(request, response, "ADMIN")) {
            return;
        }

        ArrayList<FeedbackData> list = service.getAllFeedback();

        StringBuilder json = new StringBuilder();
        json.append("{\"success\":true,\"feedback\":[");
        for (int i = 0; i < list.size(); i++) {
            FeedbackData f = list.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"complaintCode\":").append(JsonHelper.quote(f.getComplaintCode()));
            json.append(",\"citizenName\":").append(JsonHelper.quote(f.getCitizenName()));
            json.append(",\"rating\":").append(f.getRating());
            json.append(",\"comments\":").append(JsonHelper.quote(f.getComments()));
            json.append(",\"submittedAt\":").append(JsonHelper.quote(f.getSubmittedAt())).append("}");
        }
        json.append("]}");

        JsonHelper.send(response, 200, json.toString());
    }
}
