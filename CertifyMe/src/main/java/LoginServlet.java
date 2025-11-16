import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
@MultipartConfig
public class LoginServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        String regNumber = request.getParameter("regNumber");
        String password = request.getParameter("password");

        if (regNumber == null || password == null ||
                regNumber.isEmpty() || password.isEmpty()) {
            out.println("FAIL");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // ❌ NO LOWER() — STRICT CASE MATCH
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT role FROM Registration WHERE BINARY reg_id = ? AND BINARY password = ?");
            ps.setString(1, regNumber);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                HttpSession session = request.getSession();
                session.setAttribute("regNumber", regNumber);
                session.setAttribute("role", role);

                out.println("SUCCESS:" + role);
            } else {
                out.println("FAIL");
            }

            conn.close();

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
