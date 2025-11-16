import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Properties;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
@MultipartConfig
public class RegisterServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    private void sendEmail(String recipientEmail, String userName, String regId) {
        final String senderEmail = "krishnapanchajanya30@gmail.com";
        final String senderPassword = "shif vczo kcgb kuhy"; // Your app password

        try {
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

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your CertifyMe Registration ID");

            message.setText(
                "Dear " + userName + ",\n\n" +
                "Your registration was successful.\n" +
                "Your Registration ID is: " + regId + "\n\n" +
                "Regards,\nCertifyMe Team"
            );

            Transport.send(message);

        } catch (Exception e) {
            e.printStackTrace(); // SHOW REAL EMAIL ERROR
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {

            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String phone = request.getParameter("phone");
            String role = request.getParameter("role");
            String employeeId = request.getParameter("employeeId");

            String regId = "REG" + (int)(100000 + Math.random() * 900000);

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // CHECK EMAIL EXISTS
            PreparedStatement check = conn.prepareStatement(
                "SELECT email FROM Registration WHERE email=?"
            );
            check.setString(1, email);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                out.write("EMAIL_EXISTS");
                conn.close();
                return;
            }

            // SAVE IN STUDENT TABLE
            if ("student".equals(role)) {
                PreparedStatement ps1 = conn.prepareStatement(
                    "INSERT INTO Students (first_name, last_name, email, phone, role) VALUES (?, ?, ?, ?, ?)"
                );
                ps1.setString(1, firstName);
                ps1.setString(2, lastName);
                ps1.setString(3, email);
                ps1.setString(4, phone);
                ps1.setString(5, role);
                ps1.executeUpdate();
            }

            // SAVE IN TEACHER TABLE
            else {
                PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO Teachers (first_name, last_name, email, phone, employee_id, role) VALUES (?, ?, ?, ?, ?, ?)"
                );
                ps2.setString(1, firstName);
                ps2.setString(2, lastName);
                ps2.setString(3, email);
                ps2.setString(4, phone);
                ps2.setString(5, employeeId);
                ps2.setString(6, role);
                ps2.executeUpdate();
            }

            // SAVE IN REGISTRATION TABLE
            PreparedStatement ps3 = conn.prepareStatement(
                "INSERT INTO Registration (reg_id, email, password, role) VALUES (?, ?, ?, ?)"
            );
            ps3.setString(1, regId);
            ps3.setString(2, email);
            ps3.setString(3, password);
            ps3.setString(4, role);
            ps3.executeUpdate();

            conn.close();

            // SEND EMAIL
            sendEmail(email, firstName, regId);

            out.write("SUCCESS");
            return;

        } catch (Exception e) {
            e.printStackTrace(); // NOW WE SEE WHAT ERROR IS IN TOMCAT
            out.write("ERROR");
            return;
        }
    }
}
