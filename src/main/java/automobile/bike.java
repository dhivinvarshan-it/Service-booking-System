package automobile;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/bike")
public class bike extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            String bikeName = request.getParameter("bikeName");
            String userName = request.getParameter("userName");
            String contact = request.getParameter("contact");
            String start = request.getParameter("startDate");
            String end = request.getParameter("endDate");
            String priceStr = request.getParameter("bikePrice");

            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);
            long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            int pricePerDay = Integer.parseInt(priceStr);
            long totalRent = days * pricePerDay;

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/auto", "root", "dhivin27");

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bike_booking(name, bikename, quantity, date, rent) VALUES (?, ?, ?, ?, ?)"
            );
            ps.setString(1, userName);
            ps.setString(2, bikeName);
            ps.setInt(3, 1);
            ps.setString(4, start);
            ps.setLong(5, totalRent);
            ps.executeUpdate();
            con.close();

            // ✅ Show confirmation directly
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Booking Confirmation</title>");
            out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
            out.println("</head><body class='bg-dark text-white text-center p-5'>");
            out.println("<h1 class='text-success'>✅ Booking Confirmed</h1>");
            out.println("<p><strong>Bike:</strong> " + bikeName + "</p>");
            out.println("<p><strong>Name:</strong> " + userName + "</p>");
            out.println("<p><strong>From:</strong> " + start + " <strong>To:</strong> " + end + "</p>");
            out.println("<p><strong>Days:</strong> " + days + "</p>");
            out.println("<p><strong>Total Rent:</strong> ₹" + totalRent + "</p>");
            out.println("<a href='bike.html' class='btn btn-primary mt-3'>Back to Bikes</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace(out);
            out.println("<p class='text-danger'>❌ Error: " + e.getMessage() + "</p>");
        }
    }
}
