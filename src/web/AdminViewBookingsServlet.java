package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/adminBookings")
public class AdminViewBookingsServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String sql = """
            SELECT
                b.booking_id,
                c.full_name,
                c.email,
                c.phone,
                h.hotel_name,
                h.location,
                r.room_number,
                r.room_type,
                b.check_in,
                b.check_out,
                b.booking_status
            FROM bookings b

            JOIN customers c
                ON b.customer_id = c.customer_id

            JOIN rooms r
                ON b.room_id = r.room_id

            JOIN hotels h
                ON r.hotel_id = h.hotel_id

            ORDER BY b.booking_id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            PrintWriter out = response.getWriter();

            out.println("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Admin - Customer Bookings</title>

                    <style>
                        body {
                            margin: 0;
                            font-family: Arial, sans-serif;
                            background: #f4f7fb;
                        }

                        .header {
                            background: #182848;
                            color: white;
                            padding: 22px 35px;
                        }

                        .header h1 {
                            margin: 0;
                        }

                        .container {
                            width: 95%;
                            margin: 30px auto;
                        }

                        .card {
                            background: white;
                            border-radius: 12px;
                            padding: 25px;
                            box-shadow: 0 5px 20px rgba(0,0,0,0.08);
                            overflow-x: auto;
                        }

                        table {
                            width: 100%;
                            border-collapse: collapse;
                            min-width: 1100px;
                        }

                        th {
                            background: #182848;
                            color: white;
                            padding: 14px;
                            text-align: left;
                        }

                        td {
                            padding: 13px;
                            border-bottom: 1px solid #ddd;
                        }

                        tr:hover {
                            background: #f5f8ff;
                        }

                        .status {
                            font-weight: bold;
                        }

                        .empty {
                            text-align: center;
                            padding: 40px;
                            color: #777;
                        }
                    </style>
                </head>

                <body>

                <div class="header" style="
    display:flex;
    justify-content:space-between;
    align-items:center;
    flex-wrap:wrap;
    gap:15px;
">
    <h1>Stay Smart - Customer Bookings</h1>

    <a href="adminDashboard" style="
        color:white;
        background:#3498db;
        padding:12px 18px;
        border-radius:8px;
        text-decoration:none;
        font-weight:bold;
    ">
        ← Admin Dashboard
    </a>
</div>

                <div class="container">

                <div class="card">

                <table>

                <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Hotel</th>
                    <th>Location</th>
                    <th>Room</th>
                    <th>Room Type</th>
                    <th>Check-in</th>
                    <th>Check-out</th>
                    <th>Status</th>
                </tr>
                """);

            boolean found = false;

            while (rs.next()) {

                found = true;

                out.println(
                    "<tr>" +

                    "<td>" +
                    rs.getInt("booking_id") +
                    "</td>" +

                    "<td>" +
                    rs.getString("full_name") +
                    "</td>" +

                    "<td>" +
                    rs.getString("email") +
                    "</td>" +

                    "<td>" +
                    rs.getString("phone") +
                    "</td>" +

                    "<td>" +
                    rs.getString("hotel_name") +
                    "</td>" +

                    "<td>" +
                    rs.getString("location") +
                    "</td>" +

                    "<td>" +
                    rs.getString("room_number") +
                    "</td>" +

                    "<td>" +
                    rs.getString("room_type") +
                    "</td>" +

                    "<td>" +
                    rs.getDate("check_in") +
                    "</td>" +

                    "<td>" +
                    rs.getDate("check_out") +
                    "</td>" +

                    "<td class='status'>" +
                    rs.getString("booking_status") +
                    "</td>" +

                    "</tr>"
                );
            }

            if (!found) {

                out.println("""
                    <tr>
                        <td colspan="11" class="empty">
                            No customer bookings found.
                        </td>
                    </tr>
                    """);
            }

            out.println("""
                </table>

                </div>

                </div>

                </body>
                </html>
                """);

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().println(
                "Error loading customer bookings: "
                + e.getMessage()
            );
        }
    }
}