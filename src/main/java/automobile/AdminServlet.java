package automobile;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        processRequest(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        processRequest(req, res);
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String action = req.getParameter("action");
        String type = req.getParameter("type");

        try (Connection con = MyConnection.getConnection()) {
            if (con == null) {
                res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println("❌ Database connection failed! Make sure MySQL driver is in WEB-INF/lib and DB is running.");
                return;
            }

            switch (action) {
                case "add":
                    addRecord(req, con, type, out);
                    break;
                case "delete":
                    deleteRecord(req, con, type, out);
                    break;
                case "fetch":
                    fetchRecords(con, type, out);
                    break;
                default:
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.println("❌ Unknown action: " + action);
            }

        } catch (SQLException e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("❌ Server Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addRecord(HttpServletRequest req, Connection con, String type, PrintWriter out) throws SQLException {
        switch (type) {
            case "users": {
                String name = req.getParameter("name");
                String email = req.getParameter("email");
                String phone = req.getParameter("phone");
                String password = req.getParameter("password");
                String confirmpassword = req.getParameter("confirmpassword");

                if (isEmpty(name) || isEmpty(email) || isEmpty(phone) || isEmpty(password) || isEmpty(confirmpassword)) {
                    out.println("❌ All fields are required for user.");
                    return;
                }

                String sql = "INSERT INTO users(name, email, phone, password, confirmpassword) VALUES(?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, phone);
                    ps.setString(4, password);
                    ps.setString(5, confirmpassword);
                    ps.executeUpdate();
                    out.println("✅ User added successfully.");
                }
                break;
            }

            case "bike_booking": {
                String name = req.getParameter("name");
                String bikename = req.getParameter("bikename");
                String quantityStr = req.getParameter("quantity");
                String dateStr = req.getParameter("date");
                String rentStr = req.getParameter("rent");

                if (isEmpty(name) || isEmpty(bikename) || isEmpty(quantityStr) || isEmpty(dateStr) || isEmpty(rentStr)) {
                    out.println("❌ All fields are required for bike booking.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bike_booking(name, bikename, quantity, date, rent) VALUES (?,?,?,?,?)")) {
                    ps.setString(1, name);
                    ps.setString(2, bikename);
                    ps.setInt(3, Integer.parseInt(quantityStr));
                    ps.setDate(4, java.sql.Date.valueOf(dateStr));
                    ps.setLong(5, Long.parseLong(rentStr));
                    ps.executeUpdate();
                    out.println("✅ Bike booking added successfully.");
                }
                break;
            }

            case "car_booking": {
                String carName = req.getParameter("car_name");
                String userName = req.getParameter("user_name");
                String startDate = req.getParameter("start_date");
                String endDate = req.getParameter("end_date");
                String contact = req.getParameter("contact");
                String pricePerDay = req.getParameter("price_per_day");

                if (isEmpty(carName) || isEmpty(userName) || isEmpty(startDate) || isEmpty(endDate) ||
                    isEmpty(contact) || isEmpty(pricePerDay)) {
                    out.println("❌ All fields are required for car booking.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO car_booking(car_name, user_name, start_date, end_date, contact, price_per_day) VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, carName);
                    ps.setString(2, userName);
                    ps.setDate(3, java.sql.Date.valueOf(startDate));
                    ps.setDate(4, java.sql.Date.valueOf(endDate));
                    ps.setString(5, contact);
                    ps.setInt(6, Integer.parseInt(pricePerDay));
                    ps.executeUpdate();
                    out.println("✅ Car booking added successfully.");
                }
                break;
            }

            case "spare_bookings": {
                String buyerName = req.getParameter("buyerName");
                String buyerContact = req.getParameter("buyerContact");
                String spareName = req.getParameter("spareName");
                String price = req.getParameter("price");
                String quantity = req.getParameter("quantity");
                String totalAmount = req.getParameter("totalAmount");

                if (isEmpty(buyerName) || isEmpty(spareName) || isEmpty(price) || isEmpty(quantity) || isEmpty(totalAmount)) {
                    out.println("❌ All fields are required for spare booking.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO spare_bookings(buyerName, buyerContact, spareName, price, quantity, totalAmount) VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, buyerName);
                    ps.setString(2, buyerContact);
                    ps.setString(3, spareName);
                    ps.setInt(4, Integer.parseInt(price));
                    ps.setInt(5, Integer.parseInt(quantity));
                    ps.setInt(6, Integer.parseInt(totalAmount));
                    ps.executeUpdate();
                    out.println("✅ Spare booking added successfully.");
                }
                break;
            }

            case "bookings": {
                String service = req.getParameter("service");
                String name = req.getParameter("name");
                String contact = req.getParameter("contact");
                String vehicle = req.getParameter("vehicle");
                String date = req.getParameter("date");
                String time = req.getParameter("time");
                String price = req.getParameter("price");

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO bookings(service, name, contact, vehicle, date, time, price) VALUES (?,?,?,?,?,?,?)")) {
                    ps.setString(1, service);
                    ps.setString(2, name);
                    ps.setString(3, contact);
                    ps.setString(4, vehicle);
                    ps.setDate(5, date == null || date.isEmpty() ? null : java.sql.Date.valueOf(date));
                    ps.setString(6, time);
                    ps.setBigDecimal(7, price == null || price.isEmpty() ? null : new java.math.BigDecimal(price));
                    ps.executeUpdate();
                    out.println("✅ Service booking added successfully.");
                }
                break;
            }

            default:
                out.println("❌ Unknown type: " + type);
        }
    }

    private void deleteRecord(HttpServletRequest req, Connection con, String type, PrintWriter out) throws SQLException {
        String id = req.getParameter("id");
        if (isEmpty(id)) {
            out.println("❌ ID is required to delete.");
            return;
        }

        String sql = "DELETE FROM " + type + " WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                out.println("✅ Record deleted successfully.");
            } else {
                out.println("❌ No record found with given ID.");
            }
        }
    }

    private void fetchRecords(Connection con, String type, PrintWriter out) throws SQLException {
        String sql = "SELECT * FROM " + type;
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData md = rs.getMetaData();
            int colCount = md.getColumnCount();

            out.println("<table class='table table-striped'>");
            out.println("<thead><tr>");
            for (int i = 1; i <= colCount; i++) {
                out.println("<th>" + md.getColumnName(i) + "</th>");
            }
            out.println("<th>Actions</th>");
            out.println("</tr></thead><tbody>");

            while (rs.next()) {
                out.println("<tr>");
                for (int i = 1; i <= colCount; i++) {
                    out.println("<td>" + rs.getString(i) + "</td>");
                }
                out.println("<td><button class='btn btn-danger btn-sm' onclick=\"deleteData('" + type + "'," + rs.getInt("id") + ")\">Delete</button></td>");
                out.println("</tr>");
            }

            out.println("</tbody></table>");
        }
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
