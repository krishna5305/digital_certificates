import java.io.*;
import java.sql.*;
import java.util.Base64;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

@WebServlet("/VerifyCertificateServlet")
public class VerifyCertificateServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        String verifyId = request.getParameter("verifyId");

        if (verifyId == null || verifyId.trim().isEmpty()) {
            out.print("NOT_FOUND");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // CASE-SENSITIVE MATCHING
            String query =
                "SELECT student_name, upload_date, teacher_reg_id, pdf_data " +
                "FROM Certificates WHERE BINARY verification_id = ?";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, verifyId.trim());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String studentName = rs.getString("student_name");
                String uploadDate = rs.getString("upload_date");
                String teacherId = rs.getString("teacher_reg_id");

                Blob blob = rs.getBlob("pdf_data");
                InputStream is = blob.getBinaryStream();
                byte[] pdfBytes = is.readAllBytes();

                String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);

                out.print("FOUND::" + studentName + "::" + uploadDate + "::" + teacherId + "::" + base64Pdf);

            } else {
                out.print("NOT_FOUND");
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.print("NOT_FOUND");
        }
    }
}
