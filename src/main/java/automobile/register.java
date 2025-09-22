package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/register")
public class register extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String name = request.getParameter("name").trim();
        String email = request.getParameter("email").trim();
        String phone = request.getParameter("phone").trim();
        String password = request.getParameter("password").trim();
        String confirmPassword = request.getParameter("confirmPassword").trim();

        if(!password.equals(confirmPassword)) {
            out.println("<h3 style='color:red;'>❌ Passwords do not match!</h3>");
            return;
        }

        try (Connection con = MyConnection.getConnection()) {
            if(con == null){
                out.println("<h3 style='color:red;'>❌ Database connection failed!</h3>");
                return;
            }
            System.out.println("register call");
            String query = "INSERT INTO users (name, email, phone, password, confirmpassword) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, password);
            ps.setString(5, confirmPassword);

            int rowCount = ps.executeUpdate();

            if (rowCount > 0) {
                response.sendRedirect("login.html");
            } else {
                out.println("<h3 style='color:red;'>❌ Registration Failed!</h3>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3 style='color:red;'>❌ Error: " + e.getMessage() + "</h3>");
        }
    }
}
