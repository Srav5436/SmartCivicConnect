package controller;

/**
 * Backend validation. The same rules are used in the JavaScript files,
 * but the browser can be bypassed, so the server checks again.
 */
public class ValidationHelper {

    // removes spaces from both sides, and turns null into ""
    public static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }

    public static boolean isValidEmail(String email) {
        return email.length() <= 120 && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    // 10 digits, starting with 6, 7, 8 or 9
    public static boolean isValidPhone(String phone) {
        return phone.matches("^[6-9][0-9]{9}$");
    }

    // minimum 8 characters with a capital letter, small letter, digit and special character
    public static boolean isStrongPassword(String password) {
        return password.length() <= 100
            && password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,}$");
    }

    // turns "12" into 12, and anything wrong into 0
    public static int toInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
