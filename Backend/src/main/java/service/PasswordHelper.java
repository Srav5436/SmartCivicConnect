package service;

import java.security.MessageDigest;

/**
 * Converts a plain password into a SHA-256 hash (64 hex characters).
 * Only the hash is stored in the database, never the real password.
 * The same text hashed in MySQL with SHA2('text', 256) gives the same result.
 */
public class PasswordHelper {

    public static String hashPassword(String password) {
        String result = "";

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes("UTF-8"));

            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                String part = Integer.toHexString(bytes[i] & 0xff);
                if (part.length() == 1) {
                    hex.append("0");
                }
                hex.append(part);
            }
            result = hex.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}
