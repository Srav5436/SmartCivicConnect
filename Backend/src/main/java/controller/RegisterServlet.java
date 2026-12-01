package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import data.CitizenData;
import data.UserData;
import design.ProjectDesign;
import service.ProjectImplementationService;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private ProjectDesign service = new ProjectImplementationService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = ValidationHelper.clean(request.getParameter("fullName"));
        String email = ValidationHelper.clean(request.getParameter("email")).toLowerCase();
        String phone = ValidationHelper.clean(request.getParameter("phone"));
        String address = ValidationHelper.clean(request.getParameter("address"));
        String password = request.getParameter("password");
        if (password == null) {
            password = "";
        }

        // validate on the server also
        if (fullName.length() < 3 || fullName.length() > 100) {
            JsonHelper.sendMessage(response, 400, false, "Name must have 3 to 100 characters");
            return;
        }
        if (!ValidationHelper.isValidEmail(email)) {
            JsonHelper.sendMessage(response, 400, false, "Enter a valid email");
            return;
        }
        if (!ValidationHelper.isValidPhone(phone)) {
            JsonHelper.sendMessage(response, 400, false, "Enter a valid 10 digit mobile number");
            return;
        }
        if (address.length() > 255) {
            JsonHelper.sendMessage(response, 400, false, "Address is too long");
            return;
        }
        if (!ValidationHelper.isStrongPassword(password)) {
            JsonHelper.sendMessage(response, 400, false,
                "Password needs 8+ characters with capital, small, number and special character");
            return;
        }

        UserData user = new UserData();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(password);

        CitizenData citizen = new CitizenData();
        citizen.setPhone(phone);
        citizen.setAddress(address);

        int result = service.registerUser(user, citizen);

        if (result == 1) {
            JsonHelper.sendMessage(response, 200, true, "Registered successfully");
        } else if (result == -1) {
            JsonHelper.sendMessage(response, 409, false, "This email is already registered");
        } else {
            JsonHelper.sendMessage(response, 500, false, "Could not register. Please try again");
        }
    }
}
