package controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import design.ProjectDesign;
import service.ProjectImplementationService;

// GET /viewImage?file=<unique file name>  : shows an uploaded image to a logged-in user
@WebServlet("/viewImage")
public class ViewImageServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!SessionHelper.requireLogin(request, response)) {
            return;
        }

        String fileName = ValidationHelper.clean(request.getParameter("file"));

        // only a plain file name is allowed (no folders, no ".."), and it must exist in the database
        boolean unsafe = fileName.length() == 0 || fileName.contains("/") || fileName.contains("\\")
            || fileName.contains("..");
        if (unsafe || !service.imageRecordExists(fileName)) {
            JsonHelper.sendMessage(response, 404, false, "Image not found");
            return;
        }

        File file = new File(ImageUploadHelper.UPLOAD_DIR, fileName);
        if (!file.exists()) {
            JsonHelper.sendMessage(response, 404, false, "Image not found");
            return;
        }

        if (fileName.toLowerCase().endsWith(".png")) {
            response.setContentType("image/png");
        } else {
            response.setContentType("image/jpeg");
        }
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "private, max-age=3600");
        response.setContentLengthLong(file.length());

        FileInputStream in = new FileInputStream(file);
        OutputStream out = response.getOutputStream();
        byte[] buffer = new byte[4096];
        int length = in.read(buffer);
        while (length != -1) {
            out.write(buffer, 0, length);
            length = in.read(buffer);
        }
        in.close();
        out.flush();
    }
}
