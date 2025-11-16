import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/CheckAdminSession")
public class CheckAdminSession extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null && "true".equals(session.getAttribute("admin"))) {
            response.getWriter().println("OK");
        } else {
            response.getWriter().println("NO");
        }
    }
}
