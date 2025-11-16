import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/AdminLoginServlet")
public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        System.out.println("==== AdminLoginServlet CALLED ====");

        String user = request.getParameter("user");
        String pass = request.getParameter("pass");

        System.out.println("User: " + user);
        System.out.println("Pass: " + pass);

        if ("javadevelopers".equals(user) && "admin".equals(pass)) {

            HttpSession session = request.getSession(true);
            session.setAttribute("admin", "true");

            response.getWriter().write("SUCCESS");
        } else {
            response.getWriter().write("FAIL");
        }
    }
}
