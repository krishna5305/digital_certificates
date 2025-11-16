import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AdminDataServlet")
public class AdminDataServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/CertifyMeDB?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "krishna@30";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String type = request.getParameter("type");   // IMPORTANT
        if (type == null) {
            out.println("[]");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            String sql = switch (type) {
                case "certificates"  -> "SELECT id, student_name, teacher_reg_id, upload_date FROM Certificates";
                case "registration"  -> "SELECT reg_id, email, role FROM Registration";
                case "students"      -> "SELECT student_id, first_name, last_name, email, phone FROM Students";
                case "teachers"      -> "SELECT teacher_id, first_name, last_name, email, phone, employee_id FROM Teachers";
                default -> null;
            };

            if (sql == null) {
                out.println("[]");
                return;
            }

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            StringBuilder json = new StringBuilder("[");  // ARRAY FOR THAT TABLE ONLY

            while (rs.next()) {
                json.append("{");

                switch (type) {
                    case "certificates" -> {
                        json.append("\"id\":").append(rs.getInt("id")).append(",");
                        json.append("\"student_name\":\"").append(rs.getString("student_name")).append("\",");
                        json.append("\"teacher_reg_id\":\"").append(rs.getString("teacher_reg_id")).append("\",");
                        json.append("\"upload_date\":\"").append(rs.getString("upload_date")).append("\"");
                    }
                    case "registration" -> {
                        json.append("\"reg_id\":\"").append(rs.getString("reg_id")).append("\",");
                        json.append("\"email\":\"").append(rs.getString("email")).append("\",");
                        json.append("\"role\":\"").append(rs.getString("role")).append("\"");
                    }
                    case "students" -> {
                        json.append("\"student_id\":").append(rs.getInt("student_id")).append(",");
                        json.append("\"first_name\":\"").append(rs.getString("first_name")).append("\",");
                        json.append("\"last_name\":\"").append(rs.getString("last_name")).append("\",");
                        json.append("\"email\":\"").append(rs.getString("email")).append("\",");
                        json.append("\"phone\":\"").append(rs.getString("phone")).append("\"");
                    }
                    case "teachers" -> {
                        json.append("\"teacher_id\":").append(rs.getInt("teacher_id")).append(",");
                        json.append("\"first_name\":\"").append(rs.getString("first_name")).append("\",");
                        json.append("\"last_name\":\"").append(rs.getString("last_name")).append("\",");
                        json.append("\"email\":\"").append(rs.getString("email")).append("\",");
                        json.append("\"phone\":\"").append(rs.getString("phone")).append("\",");
                        json.append("\"employee_id\":\"").append(rs.getString("employee_id")).append("\"");
                    }
                }

                json.append("},");
            }

            if (json.charAt(json.length() - 1) == ',')
                json.deleteCharAt(json.length() - 1);  // remove last comma

            json.append("]");

            conn.close();
            out.println(json.toString());

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
