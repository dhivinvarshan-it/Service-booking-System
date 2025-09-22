package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/spare")
public class spare extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String buyerName = request.getParameter("buyerName");
        String buyerContact = request.getParameter("buyerContact");
        String spareName = request.getParameter("spareName");

        int price = 0, quantity = 0;
        try {
            price = Integer.parseInt(request.getParameter("sparePrice"));
            quantity = Integer.parseInt(request.getParameter("spareQty"));
        } catch (NumberFormatException e) {
            out.print("{\"status\":\"error\",\"message\":\"Invalid price or quantity\"}");
            return;
        }

        int totalAmount = price * quantity;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/auto", "root", "dhivin27")) {

                String sql = "INSERT INTO spare_bookings (buyerName, buyerContact, spareName, price, quantity, totalAmount) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, buyerName);
                ps.setString(2, buyerContact);
                ps.setString(3, spareName);
                ps.setInt(4, price);
                ps.setInt(5, quantity);
                ps.setInt(6, totalAmount);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("✅ Booking saved for " + buyerName);
                    out.print("{\"status\":\"success\"}");
                } else {
                    out.print("{\"status\":\"error\",\"message\":\"Insert failed\"}");
                }
            }
        } catch (SQLException sqlEx) {
            sqlEx.printStackTrace();
            out.print("{\"status\":\"error\",\"message\":\"SQL Error: " + sqlEx.getMessage() + "\"}");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            out.print("{\"status\":\"error\",\"message\":\"JDBC Driver not found\"}");
        }
    }
}
