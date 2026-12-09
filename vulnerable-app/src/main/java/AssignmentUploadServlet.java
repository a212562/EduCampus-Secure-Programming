import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/uploadAssignment")
@MultipartConfig
public class AssignmentUploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Part filePart = request.getPart("assignmentFile");
        // FLAW 3A: Trusts raw client-supplied filename (enables path traversal like ../../shell.jsp)
        String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

        // FLAW 3B: Saves directly inside the public web root (/uploads/)
        String uploadPath = getServletContext().getRealPath("") + File.separator + "uploads";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // FLAW 3C: No extension or magic-byte validation (allows executable .jsp/.war web shells)
        filePart.write(uploadPath + File.separator + fileName);

        response.getWriter().println("Assignment uploaded successfully: " + fileName);
    }
}
