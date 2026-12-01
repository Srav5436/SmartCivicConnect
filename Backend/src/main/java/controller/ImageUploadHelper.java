package controller;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import javax.servlet.http.Part;

/**
 * Checks and saves uploaded images.
 * Images are saved in a folder OUTSIDE the project, so they are not lost when the project is redeployed:
 *     C:\Users\<your name>\SmartCivicConnectUploads
 * Only the unique file name is stored in the complaint_images table.
 */
public class ImageUploadHelper {

    public static final String UPLOAD_DIR =
        System.getProperty("user.home") + File.separator + "SmartCivicConnectUploads";

    public static final long MAX_SIZE = 2 * 1024 * 1024; // 2 MB

    // true when the user really chose a file
    public static boolean hasFile(Part part) {
        return part != null && part.getSize() > 0;
    }

    // returns "" when the image is fine, otherwise the error message
    public static String validateImage(Part part) throws IOException {
        if (part.getSize() > MAX_SIZE) {
            return "Image size must be less than 2 MB";
        }

        String name = part.getSubmittedFileName();
        if (name == null) {
            return "Invalid image file";
        }
        name = name.toLowerCase();

        boolean isJpg = name.endsWith(".jpg") || name.endsWith(".jpeg");
        boolean isPng = name.endsWith(".png");
        if (!isJpg && !isPng) {
            return "Only JPG, JPEG or PNG images are allowed";
        }

        // check the first bytes of the file, so a renamed .exe or .txt is rejected
        byte[] head = new byte[8];
        InputStream in = part.getInputStream();
        int count = in.read(head);
        in.close();

        if (count < 4) {
            return "Invalid image file";
        }

        boolean jpgSignature = (head[0] & 0xff) == 0xFF && (head[1] & 0xff) == 0xD8 && (head[2] & 0xff) == 0xFF;
        boolean pngSignature = (head[0] & 0xff) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G';

        if (isJpg && !jpgSignature) {
            return "The file is not a real JPG image";
        }
        if (isPng && !pngSignature) {
            return "The file is not a real PNG image";
        }
        return "";
    }

    // saves the file with a unique name and returns that name
    public static String saveImage(Part part) throws IOException {
        File folder = new File(UPLOAD_DIR);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String original = part.getSubmittedFileName().toLowerCase();
        String extension = ".jpg";
        if (original.endsWith(".png")) {
            extension = ".png";
        }

        String fileName = UUID.randomUUID().toString() + extension;
        File target = new File(folder, fileName);

        InputStream in = part.getInputStream();
        FileOutputStream out = new FileOutputStream(target);
        byte[] buffer = new byte[4096];
        int length = in.read(buffer);
        while (length != -1) {
            out.write(buffer, 0, length);
            length = in.read(buffer);
        }
        out.close();
        in.close();

        return fileName;
    }

    // used when the database save fails after the file was already written
    public static void deleteImage(String fileName) {
        File file = new File(UPLOAD_DIR, fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}
