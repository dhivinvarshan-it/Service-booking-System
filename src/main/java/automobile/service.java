package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/service")
public class service extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // DB Connection details (change as per your system)
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/auto";
    private static final String JDBC_USER = "root";   // change if different
    private static final String JDBC_PASS = "dhivin27"; // change to your MySQL password

    public service() {
        super();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Collect form parameters
        String serviceName = request.getParameter("serviceName");
        String custName    = request.getParameter("custName");
        String custContact = request.getParameter("custContact");
        String vehicle     = request.getParameter("vehicleModel");
        String date        = request.getParameter("serviceDate");
        String time        = request.getParameter("serviceTime");
        String price       = request.getParameter("servicePrice");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);

            // Check for duplicate booking (same service + date + time)
            PreparedStatement check = con.prepareStatement(
                "SELECT * FROM bookings WHERE service=? AND date=? AND time=?");
            check.setString(1, serviceName);
            check.setString(2, date);
            check.setString(3, time);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                // Duplicate found
                out.println("<html><body style='font-family:Arial; background:#111; color:white;'>");
                out.println("<h2 style='color:red;'>❌ Slot Unavailable</h2>");
                out.println("<p>The selected time slot (" + time + ") for " + serviceName + " on " + date + " is already booked.</p>");
                out.println("<a href='service.html' style='color:yellow;'>Go Back & Choose Another Slot</a>");
                out.println("</body></html>");
            } else {
                // Insert booking
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bookings(service, name, contact, vehicle, date, time, price) VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setString(1, serviceName);
                ps.setString(2, custName);
                ps.setString(3, custContact);
                ps.setString(4, vehicle);
                ps.setString(5, date);
                ps.setString(6, time);
                ps.setString(7, price);

                ps.executeUpdate();

                // Confirmation page
                out.println("<html><body style='font-family:Arial; background:#111; color:white;'>");
                out.println("<h2 style='color:lightgreen;'>✅ Booking Confirmed</h2>");
                out.println("<p><b>Service:</b> " + serviceName + "</p>");
                out.println("<p><b>Name:</b> " + custName + "</p>");
                out.println("<p><b>Contact:</b> " + custContact + "</p>");
                out.println("<p><b>Vehicle:</b> " + vehicle + "</p>");
                out.println("<p><b>Date:</b> " + date + "</p>");
                out.println("<p><b>Time:</b> " + time + "</p>");
                out.println("<p><b>Total:</b> ₹" + price + "</p>");
                out.println("<br><a href='spare.html' style='color:yellow;'>Book Another Service</a>");
                out.println("</body></html>");
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.println("<html><body><h3 style='color:red;'>Error: " + e.getMessage() + "</h3></body></html>");
        }
    }
}
