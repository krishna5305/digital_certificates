import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.Properties;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet("/UploadCertificateServlet")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class UploadCertificateServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        String teacherRegId = (session != null) ? (String) session.getAttribute("regNumber") : null;

        if (teacherRegId == null) {
            out.print("FAIL:SESSION_EXPIRED");
            return;
        }

        String oldVerificationId = request.getParameter("oldVerificationId");
        String studentName = request.getParameter("studentName");
        String studentEmail = request.getParameter("studentEmail");
        String verificationId = request.getParameter("verificationId");
        Part filePart = request.getPart("certificateFile");
        LocalDate today = LocalDate.now();

        if (filePart == null || studentName == null || studentEmail == null || verificationId == null) {
            out.print("FAIL");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // Delete old record for reupload
            if (oldVerificationId != null && !oldVerificationId.trim().isEmpty()) {
                PreparedStatement del = conn.prepareStatement(
                        "DELETE FROM Certificates WHERE BINARY verification_id = ?");
                del.setString(1, oldVerificationId);
                del.executeUpdate();
            }

            // Correct column order based on your table
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Certificates " +
                    "(student_name, teacher_reg_id, verification_id, upload_date, pdf_data, student_email) " +
                    "VALUES (?, ?, ?, ?, ?, ?)");

            ps.setString(1, studentName);
            ps.setString(2, teacherRegId);
            ps.setString(3, verificationId);
            ps.setDate(4, Date.valueOf(today));
            ps.setBinaryStream(5, filePart.getInputStream());
            ps.setString(6, studentEmail);

            ps.executeUpdate();
            ps.close();
            conn.close();

            sendEmail(studentEmail, studentName, verificationId);

            out.print("SUCCESS");

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }

    private void sendEmail(String recipientEmail, String studentName, String verificationId) {
        final String senderEmail = "krishnapanchajanya30@gmail.com";
        final String senderPassword = "shif vczo kcgb kuhy";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your Certificate Verification ID");
            message.setText(
                    "Dear " + studentName + ",\n\n" +
                            "Your certificate has been successfully uploaded.\n" +
                            "Verification ID: " + verificationId + "\n\n" +
                            "Best regards,\nCertifyMe Team");

            Transport.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
