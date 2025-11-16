import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AdminDeleteServlet")
public class AdminDeleteServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        String table = request.getParameter("table");   // lowercase from HTML
        String id = request.getParameter("id");

        if (table == null || id == null) {
            out.println("FAIL");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            String sql = switch (table) {
                case "certificates"  -> "DELETE FROM Certificates WHERE id = ?";
                case "registration"  -> "DELETE FROM Registration WHERE reg_id = ?";
                case "students"      -> "DELETE FROM Students WHERE student_id = ?";
                case "teachers"      -> "DELETE FROM Teachers WHERE teacher_id = ?";
                default -> null;
            };

            if (sql == null) {
                out.println("FAIL");
                return;
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, id);

            int rows = ps.executeUpdate();

            conn.close();
            out.println(rows > 0 ? "SUCCESS" : "FAIL");

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
