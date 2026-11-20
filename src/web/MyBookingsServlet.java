
package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Locale;

@WebServlet("/myBookings")
public class MyBookingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("user_id") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        int userId = (Integer) session.getAttribute("user_id");

        String sql = """
            SELECT
                b.booking_id,
                h.hotel_name,
                h.location,
                r.room_number,
                r.room_type,
                r.price,
                b.check_in,
                b.check_out,
                b.booking_status,
                CASE
                    WHEN EXISTS (
                        SELECT 1
                        FROM payments p
                        WHERE p.booking_id = b.booking_id
                          AND p.payment_status = 'Paid'
                    )
                    THEN 'Paid'
                    ELSE 'Unpaid'
                END AS payment_status
            FROM bookings b
            JOIN customers c
                ON b.customer_id = c.customer_id
            JOIN rooms r
                ON b.room_id = r.room_id
            JOIN hotels h
                ON r.hotel_id = h.hotel_id
            WHERE c.user_id = ?
            ORDER BY b.booking_id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                PrintWriter out = response.getWriter();

                out.println("""
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport"
                              content="width=device-width, initial-scale=1.0">
                        <title>Stay Smart - My Bookings</title>
                        <style>
                            * {
                                box-sizing: border-box;
                                margin: 0;
                                padding: 0;
                                font-family: Arial, sans-serif;
                            }
                            body {
                                min-height: 100vh;
                                padding: 30px;
                                background: linear-gradient(135deg, #667eea, #764ba2);
                            }
                            .container {
                                max-width: 1100px;
                                margin: auto;
                            }
                            .header {
                                background: white;
                                padding: 22px 25px;
                                border-radius: 16px;
                                margin-bottom: 25px;
                                display: flex;
                                justify-content: space-between;
                                align-items: center;
                                box-shadow: 0 8px 30px rgba(0,0,0,.18);
                            }
                            .header h1 {
                                color: #182848;
                                font-size: 28px;
                            }
                            .header a {
                                color: #182848;
                                text-decoration: none;
                                font-weight: bold;
                                padding: 10px 16px;
                                border-radius: 8px;
                                background: #eef1ff;
                            }
                            .booking-card {
                                background: white;
                                padding: 25px;
                                border-radius: 16px;
                                margin-bottom: 20px;
                                box-shadow: 0 8px 30px rgba(0,0,0,.18);
                            }
                            .hotel-name {
                                color: #182848;
                                font-size: 24px;
                                margin-bottom: 15px;
                            }
                            .details {
                                display: grid;
                                grid-template-columns: repeat(2, 1fr);
                                gap: 12px;
                                margin-bottom: 20px;
                            }
                            .detail {
                                background: #f5f7fc;
                                padding: 12px;
                                border-radius: 8px;
                                color: #444;
                                overflow-wrap: anywhere;
                            }
                            .detail strong {
                                color: #182848;
                            }
                            .status, .payment-status {
                                display: inline-block;
                                padding: 7px 14px;
                                border-radius: 20px;
                                font-weight: bold;
                                margin: 0 8px 18px 0;
                            }
                            .status {
                                background: #d4edda;
                                color: #155724;
                            }
                            .payment-status {
                                background: #fff3cd;
                                color: #856404;
                            }
                            .payment-status.paid {
                                background: #d4edda;
                                color: #155724;
                            }
                            .price {
                                font-size: 24px;
                                font-weight: bold;
                                color: #182848;
                                margin-bottom: 18px;
                            }
                            .pay-btn, .paid-btn {
                                display: inline-block;
                                padding: 12px 25px;
                                border-radius: 8px;
                                font-weight: bold;
                                text-decoration: none;
                            }
                            .pay-btn {
                                background: #182848;
                                color: white;
                            }
                            .pay-btn:hover {
                                background: #243b68;
                            }
                            .paid-btn {
                                background: #28a745;
                                color: white;
                            }
                            .empty {
                                background: white;
                                padding: 50px;
                                text-align: center;
                                border-radius: 16px;
                                box-shadow: 0 8px 30px rgba(0,0,0,.18);
                            }
                            .empty h2 {
                                color: #182848;
                                margin-bottom: 10px;
                            }
                            .empty p {
                                color: #666;
                                margin-bottom: 20px;
                            }
                            .browse {
                                display: inline-block;
                                padding: 12px 22px;
                                background: #182848;
                                color: white;
                                text-decoration: none;
                                border-radius: 8px;
                            }
                            @media (max-width: 700px) {
                                body {
                                    padding: 15px;
                                }
                                .header {
                                    flex-direction: column;
                                    gap: 15px;
                                    text-align: center;
                                }
                                .details {
                                    grid-template-columns: 1fr;
                                }
                            }
                        </style>
                    </head>
                    <body>
                    <div class="container">
                        <div class="header">
                            <h1>My Bookings</h1>
                            <a href="hotels">Browse Hotels</a>
                        </div>
                    """);

                boolean hasBookings = false;

                while (rs.next()) {

                    hasBookings = true;

                    int bookingId = rs.getInt("booking_id");
                    String hotelName = rs.getString("hotel_name");
                    String location = rs.getString("location");
                    String roomNumber = rs.getString("room_number");
                    String roomType = rs.getString("room_type");
                    double price = rs.getDouble("price");

                    String checkIn = String.valueOf(rs.getDate("check_in"));
                    String checkOut = String.valueOf(rs.getDate("check_out"));

                    String bookingStatus = rs.getString("booking_status");
                    String paymentStatus = rs.getString("payment_status");

                    boolean isPaid = "Paid".equalsIgnoreCase(paymentStatus);

                    out.println("<div class=\"booking-card\">");

                    out.println("<div class=\"hotel-name\">"
                            + escapeHtml(hotelName) + "</div>");

                    out.println("<div class=\"details\">");

                    printDetail(out, "Booking ID", String.valueOf(bookingId));
                    printDetail(out, "Location", location);
                    printDetail(out, "Room", roomNumber);
                    printDetail(out, "Room Type", roomType);
                    printDetail(out, "Check-in", checkIn);
                    printDetail(out, "Check-out", checkOut);

                    out.println("</div>");

                    out.println("<div class=\"status\">"
                            + escapeHtml(bookingStatus) + "</div>");

                    out.println("<div class=\"payment-status"
                            + (isPaid ? " paid" : "") + "\">Payment: "
                            + (isPaid ? "Paid" : "Unpaid")
                            + "</div>");

                    out.println("<div class=\"price\">Amount: Rs. "
                            + String.format(Locale.US, "%.2f", price)
                            + "</div>");

                    if (isPaid) {

                        out.println("""
                            <span class="paid-btn">
                                Payment Completed
                            </span>
                            """);

                    } else if (!"Cancelled".equalsIgnoreCase(bookingStatus)) {

                        out.println("<a class=\"pay-btn\" href=\""
                                + request.getContextPath()
                                + "/payment?booking_id="
                                + bookingId
                                + "\">Pay Now</a>");

                    } else {

                        out.println("""
                            <span class="paid-btn">
                                Booking Cancelled
                            </span>
                            """);
                    }

                    out.println("</div>");
                }

                if (!hasBookings) {
                    out.println("""
                        <div class="empty">
                            <h2>No Bookings Found</h2>
                            <p>You have not booked any hotel rooms yet.</p>
                            <a class="browse" href="hotels">Browse Hotels</a>
                        </div>
                        """);
                }

                out.println("""
                    </div>
                    </body>
                    </html>
                    """);
            }

        } catch (Exception e) {
            log("Error loading customer bookings", e);

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                    "Unable to load bookings. Check the Tomcat log.");
        }
    }

    private void printDetail(
            PrintWriter out,
            String label,
            String value) {

        out.println("<div class=\"detail\"><strong>"
                + escapeHtml(label) + ":</strong> "
                + escapeHtml(value) + "</div>");
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}

