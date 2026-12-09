
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/uploadAssignment")
@MultipartConfig(
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 11 * 1024 * 1024
)
public class AssignmentUploadServlet extends HttpServlet {

    private static final String UPLOAD_DIRECTORY =
            System.getProperty("user.home")
            + File.separator + "educampus-uploads";

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        Part filePart = request.getPart("assignmentFile");

        if (filePart == null || filePart.getSize() == 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Please select a file.");
            return;
        }

        // Get the original filename safely
        String originalName = filePart.getSubmittedFileName();

        if (originalName == null || originalName.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid filename.");
            return;
        }

        // Extract only the file extension
        originalName = originalName.replace("\\", "/");

        String fileName = originalName.substring(
                originalName.lastIndexOf("/") + 1);

        int dotIndex = fileName.lastIndexOf(".");

        if (dotIndex <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid file extension.");
            return;
        }

        String extension = fileName.substring(dotIndex)
                .toLowerCase(Locale.ROOT);

        // Allow only supported assignment file types
        if (!extension.equals(".pdf")
                && !extension.equals(".doc")
                && !extension.equals(".docx")) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("File type not allowed.");
            return;
        }

        // Validate file signature
        byte[] signature = new byte[8];

        try (InputStream input = filePart.getInputStream()) {
            int bytesRead = input.read(signature);

            boolean validFile = false;

            if (bytesRead >= 5 && extension.equals(".pdf")) {
                validFile = signature[0] == '%'
                        && signature[1] == 'P'
                        && signature[2] == 'D'
                        && signature[3] == 'F'
                        && signature[4] == '-';
            }

            if (bytesRead >= 8 && extension.equals(".doc")) {
                byte[] docSignature = {
                    (byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0,
                    (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1
                };

                validFile = java.util.Arrays.equals(
                        signature, docSignature);
            }

            if (bytesRead >= 4 && extension.equals(".docx")) {
                validFile = signature[0] == 'P'
                        && signature[1] == 'K'
                        && signature[2] == 3
                        && signature[3] == 4;
            }

            if (!validFile) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println(
                        "File content does not match the file extension.");
                return;
            }
        }

        // Store files outside the public web directory
        Path uploadDir = Paths.get(UPLOAD_DIRECTORY);
        Files.createDirectories(uploadDir);

        // Generate a random filename instead of trusting user input
        String storedFileName = UUID.randomUUID().toString() + extension;

        Path destination = uploadDir.resolve(storedFileName);

        try (InputStream input = filePart.getInputStream()) {
            Files.copy(input, destination);
        }

        response.getWriter().println(
                "Assignment uploaded successfully.");
    }
}
