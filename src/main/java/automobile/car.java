package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.text.SimpleDateFormat;

@WebServlet("/car")
public class car extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Database credentials
    private final String dbURL = "jdbc:mysql://localhost:3306/auto";
    private final String dbUser = "root";
    private final String dbPass = "dhivin27";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String carName = request.getParameter("carName");
        String userName = request.getParameter("userName");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        String contact = request.getParameter("contact");
        int pricePerDay = Integer.parseInt(request.getParameter("carPrice"));

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        try {
            Connection con = DriverManager.getConnection(dbURL, dbUser, dbPass);

            // Check availability
            String checkQuery = "SELECT * FROM car_booking WHERE car_name=? AND NOT (end_date < ? OR start_date > ?)";
            PreparedStatement pst = con.prepareStatement(checkQuery);
            pst.setString(1, carName);
            pst.setDate(2, java.sql.Date.valueOf(startDateStr));
            pst.setDate(3, java.sql.Date.valueOf(endDateStr));
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                // Car unavailable
                out.println("<html><body style='background:#121212;color:white;text-align:center;'>");
                out.println("<h1 style='color:red;'>❌ Car Unavailable</h1>");
                out.println("<p>The car <strong>" + carName + "</strong> is already booked for the selected date range.</p>");
                out.println("<a href='car.html' style='color:yellow;'>Back to Cars</a>");
                out.println("</body></html>");
            } else {
                // Insert booking
                String insertQuery = "INSERT INTO car_booking (car_name, user_name, start_date, end_date, contact, price_per_day) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement insertPst = con.prepareStatement(insertQuery);
                insertPst.setString(1, carName);
                insertPst.setString(2, userName);
                insertPst.setDate(3, java.sql.Date.valueOf(startDateStr));
                insertPst.setDate(4, java.sql.Date.valueOf(endDateStr));
                insertPst.setString(5, contact);
                insertPst.setInt(6, pricePerDay);

                insertPst.executeUpdate();

                // Calculate total price
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                java.util.Date start = sdf.parse(startDateStr);
                java.util.Date end = sdf.parse(endDateStr);
                long diff = end.getTime() - start.getTime();
                int days = (int) (diff / (1000 * 60 * 60 * 24)) + 1;
                int totalAmount = days * pricePerDay;

                // Booking confirmed
                out.println("<html><body style='background:#121212; color:white; text-align:center;'>");
                out.println("<h1>✅ Booking Confirmed</h1>");
                out.println("<p><strong>Car:</strong> " + carName + "</p>");
                out.println("<p><strong>Name:</strong> " + userName + "</p>");
                out.println("<p><strong>From:</strong> " + startDateStr + "</p>");
                out.println("<p><strong>To:</strong> " + endDateStr + "</p>");
                out.println("<p><strong>Days:</strong> " + days + "</p>");
                out.println("<p><strong>Total Amount:</strong> ₹" + totalAmount + "</p>");
                out.println("<a href='car.html' style='color:yellow;'>Back to Cars</a>");
                out.println("</body></html>");
            }

            con.close();
        } catch (Exception e) {
            out.println("<h1>Error: " + e.getMessage() + "</h1>");
            e.printStackTrace();
        }
    }
}
 	