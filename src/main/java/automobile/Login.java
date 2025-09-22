package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/login")
public class Login extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String email = request.getParameter("email").trim();
        String password = request.getParameter("password").trim();

        try (Connection conn = MyConnection.getConnection()) {
            if (conn == null) {
                response.getWriter().println("<p style='color:red;'>Database connection failed!</p>");
                return;
            }

            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        HttpSession session = request.getSession();
                        session.setAttribute("userEmail", email);
                        boolean isAdmin = email.equalsIgnoreCase("admin@gmail.com");
                        session.setAttribute("isAdmin", isAdmin);

                        if (isAdmin) {
                            response.sendRedirect("adminDashboard.jsp");
                        } else {
                            response.sendRedirect("home.html");
                        }
                    } else {
                        response.setContentType("text/html");
                        response.getWriter().println("<p style='color:red;text-align:center;margin-top:20px;'>Invalid Email or Password</p>");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }
    }
}
