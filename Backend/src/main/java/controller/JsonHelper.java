package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.http.HttpServletResponse;

import data.ComplaintData;
import data.HistoryData;
import data.ImageData;

/**
 * Small helper used by every servlet to build and send JSON text.
 * We build the JSON by hand with StringBuilder so no extra library is needed.
 */
public class JsonHelper {

    // makes text safe to place between double quotes in JSON
    public static String escape(String text) {
        if (text == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '"') {
                result.append("\\\"");
            } else if (ch == '\\') {
                result.append("\\\\");
            } else if (ch == '\n') {
                result.append("\\n");
            } else if (ch == '\r') {
                result.append("\\r");
            } else if (ch == '\t') {
                result.append("\\t");
            } else if (ch < 32) {
                result.append(String.format("\\u%04x", (int) ch));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    // "text" with quotes. A null value becomes an empty string.
    public static String quote(String text) {
        return "\"" + escape(text) + "\"";
    }

    // writes the JSON text to the browser with the given HTTP status code
    public static void send(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    // {"success":true/false,"message":"..."}
    public static void sendMessage(HttpServletResponse response, int status, boolean success, String message)
            throws IOException {
        String json = "{\"success\":" + success + ",\"message\":" + quote(message) + "}";
        send(response, status, json);
    }

    // used when the user is not logged in or has the wrong role
    public static void sendUnauthorized(HttpServletResponse response, int status, String message)
            throws IOException {
        String json = "{\"success\":false,\"unauthorized\":true,\"message\":" + quote(message) + "}";
        send(response, status, json);
    }

    public static String complaintToJson(ComplaintData c) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"complaintCode\":").append(quote(c.getComplaintCode())).append(",");
        sb.append("\"category\":").append(quote(c.getCategory())).append(",");
        sb.append("\"description\":").append(quote(c.getDescription())).append(",");
        sb.append("\"areaName\":").append(quote(c.getAreaName())).append(",");
        sb.append("\"landmark\":").append(quote(c.getLandmark())).append(",");
        sb.append("\"priority\":").append(quote(c.getPriority())).append(",");
        sb.append("\"status\":").append(quote(c.getStatus())).append(",");
        sb.append("\"departmentId\":").append(c.getDepartmentId()).append(",");
        sb.append("\"departmentName\":").append(quote(c.getDepartmentName())).append(",");
        sb.append("\"citizenName\":").append(quote(c.getCitizenName())).append(",");
        sb.append("\"submittedAt\":").append(quote(c.getSubmittedAt())).append(",");
        sb.append("\"feedbackGiven\":").append(c.isFeedbackGiven());
        sb.append("}");
        return sb.toString();
    }

    public static String complaintListToJson(ArrayList<ComplaintData> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(complaintToJson(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String historyListToJson(ArrayList<HistoryData> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            HistoryData h = list.get(i);
            if (i > 0) {
                sb.append(",");
            }
            sb.append("{");
            sb.append("\"status\":").append(quote(h.getStatus())).append(",");
            sb.append("\"remarks\":").append(quote(h.getRemarks())).append(",");
            sb.append("\"updatedByName\":").append(quote(h.getUpdatedByName())).append(",");
            sb.append("\"role\":").append(quote(h.getRole())).append(",");
            sb.append("\"updatedAt\":").append(quote(h.getUpdatedAt()));
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    public static String imageListToJson(ArrayList<ImageData> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            ImageData img = list.get(i);
            if (i > 0) {
                sb.append(",");
            }
            sb.append("{");
            sb.append("\"imagePath\":").append(quote(img.getImagePath())).append(",");
            sb.append("\"imageType\":").append(quote(img.getImageType())).append(",");
            sb.append("\"uploadedAt\":").append(quote(img.getUploadedAt()));
            sb.append("}");
        }
        sb.append("]");
        return sb.toString();
    }
}
