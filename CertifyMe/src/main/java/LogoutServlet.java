import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get existing session, do not create a new one
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();  // Destroy session
        }

        // Send OK status back to frontend
        response.setStatus(HttpServletResponse.SC_OK);
    }
}
