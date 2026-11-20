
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
import java.sql.SQLException;
import java.text.DecimalFormat;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final DecimalFormat MONEY =
            new DecimalFormat("#,##0.00");

    // ============================================================
    // GET: DISPLAY PAYMENT PAGE
    // ============================================================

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
        String bookingIdText = request.getParameter("booking_id");

        int bookingId;

        try {
            bookingId = Integer.parseInt(
                    bookingIdText == null ? "" : bookingIdText.trim());

            if (bookingId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showMessage(response, "Invalid Booking ID",
                    "Please open the payment page from your booking.",
                    request.getContextPath() + "/myBookings");
            return;
        }

        String sql = """
            SELECT
                b.booking_id,
                c.full_name,
                h.hotel_name,
                r.room_number,
                r.room_type,
                r.price,
                b.check_in,
                b.check_out,
                b.booking_status,
                p.payment_id,
                p.payment_method,
                p.payment_status,
                p.payment_date
            FROM bookings b
            JOIN customers c ON b.customer_id = c.customer_id
            JOIN rooms r ON b.room_id = r.room_id
            JOIN hotels h ON r.hotel_id = h.hotel_id
            LEFT JOIN payments p ON b.booking_id = p.booking_id
                AND p.payment_status = 'Paid'
            WHERE b.booking_id = ?
              AND c.user_id = ?
            ORDER BY p.payment_id DESC
            LIMIT 1
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    showMessage(response, "Booking Not Found",
                            "This booking does not exist or does not belong to your account.",
                            request.getContextPath() + "/myBookings");
                    return;
                }

                int actualBookingId = rs.getInt("booking_id");
                double amount = rs.getDouble("price");
                String paymentStatus = rs.getString("payment_status");

                PrintWriter out = response.getWriter();

                out.println("""
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport"
                              content="width=device-width, initial-scale=1.0">
                        <title>Stay Smart - Payment</title>
                        <style>
                            * {
                                box-sizing: border-box;
                                font-family: Arial, sans-serif;
                            }
                            body {
                                margin: 0;
                                min-height: 100vh;
                                display: flex;
                                justify-content: center;
                                align-items: center;
                                padding: 25px;
                                background: linear-gradient(135deg,
                                    #667eea, #764ba2);
                            }
                            .payment-card {
                                width: 460px;
                                max-width: 100%;
                                background: white;
                                padding: 30px;
                                border-radius: 18px;
                                box-shadow: 0 10px 40px
                                    rgba(0,0,0,0.20);
                            }
                            h1 {
                                text-align: center;
                                color: #182848;
                                margin-top: 0;
                            }
                            .booking-info {
                                background: #f5f7fc;
                                padding: 18px;
                                border-radius: 12px;
                                margin: 20px 0;
                            }
                            .booking-info p {
                                margin: 11px 0;
                                color: #444;
                                overflow-wrap: anywhere;
                            }
                            .amount {
                                font-size: 22px;
                                font-weight: bold;
                                color: #182848 !important;
                            }
                            label {
                                display: block;
                                margin: 15px 0 7px;
                                font-weight: bold;
                                color: #333;
                            }
                            select {
                                width: 100%;
                                padding: 13px;
                                border: 1px solid #ccc;
                                border-radius: 8px;
                                font-size: 15px;
                                background: white;
                            }
                            button, .link-button {
                                display: block;
                                width: 100%;
                                margin-top: 20px;
                                padding: 13px;
                                border: none;
                                border-radius: 8px;
                                background: #182848;
                                color: white;
                                font-size: 16px;
                                font-weight: bold;
                                text-align: center;
                                text-decoration: none;
                                cursor: pointer;
                            }
                            button:hover, .link-button:hover {
                                background: #243b68;
                            }
                            .back-link {
                                display: block;
                                text-align: center;
                                margin-top: 18px;
                                color: #182848;
                                text-decoration: none;
                            }
                            .paid {
                                padding: 12px;
                                background: #e5f7eb;
                                color: #176b35;
                                border-radius: 8px;
                                text-align: center;
                                font-weight: bold;
                            }
                        </style>
                    </head>
                    <body>
                    <main class="payment-card">
                        <h1>Stay Smart Payment</h1>
                        <div class="booking-info">
                    """);

                out.println("<p><strong>Booking ID:</strong> "
                        + actualBookingId + "</p>");
                out.println("<p><strong>Customer:</strong> "
                        + escapeHtml(rs.getString("full_name")) + "</p>");
                out.println("<p><strong>Hotel:</strong> "
                        + escapeHtml(rs.getString("hotel_name")) + "</p>");
                out.println("<p><strong>Room:</strong> "
                        + escapeHtml(rs.getString("room_number")) + " - "
                        + escapeHtml(rs.getString("room_type")) + "</p>");
                out.println("<p><strong>Check-in:</strong> "
                        + rs.getDate("check_in") + "</p>");
                out.println("<p><strong>Check-out:</strong> "
                        + rs.getDate("check_out") + "</p>");
                out.println("<p class='amount'>Amount: Rs. "
                        + MONEY.format(amount) + "</p>");

                out.println("</div>");

                if ("Paid".equalsIgnoreCase(paymentStatus)) {
                    out.println("""
                        <div class="paid">
                            This booking has already been paid.
                        </div>
                        """);
                    out.println("<p><strong>Payment Method:</strong> "
                            + escapeHtml(rs.getString("payment_method"))
                            + "</p>");
                    out.println("<p><strong>Payment Date:</strong> "
                            + rs.getDate("payment_date") + "</p>");
                } else if ("Cancelled".equalsIgnoreCase(
                        rs.getString("booking_status"))) {
                    out.println("""
                        <div class="paid">
                            Payment is unavailable for a cancelled booking.
                        </div>
                        """);
                } else {
                    out.println("""
                        <form action="
                        """ + request.getContextPath() + """
                        /payment" method="post">
                        """);

                    // Correctly generate one complete hidden field.
                    out.println("<input type=\"hidden\" name=\"booking_id\" value=\""
                            + actualBookingId + "\">");

                    out.println("""
                        <label for="payment_method">Payment Method</label>
                        <select id="payment_method"
                                name="payment_method" required>
                            <option value="">Select Payment Method</option>
                            <option value="UPI">UPI</option>
                            <option value="Card">Card</option>
                            <option value="Cash">Cash</option>
                        </select>
                        <button type="submit">Confirm Payment</button>
                        </form>
                        """);
                }

                out.println("<a class=\"back-link\" href=\""
                        + request.getContextPath()
                        + "/myBookings\">Back to My Bookings</a>");

                out.println("""
                    </main>
                    </body>
                    </html>
                    """);
            }

        } catch (Exception e) {
            log("Unable to display payment page", e);
            showMessage(response, "Payment Error",
                    "The payment page could not be loaded. Check the Tomcat log.",
                    request.getContextPath() + "/myBookings");
        }
    }

    // ============================================================
    // POST: VALIDATE AND SAVE PAYMENT
    // ============================================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("user_id") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.html");
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");
        String bookingIdText = request.getParameter("booking_id");
        String paymentMethod = request.getParameter("payment_method");

        int bookingId;

        try {
            bookingId = Integer.parseInt(
                    bookingIdText == null ? "" : bookingIdText.trim());

            if (bookingId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showMessage(response, "Invalid Booking ID",
                    "The booking ID was missing or invalid. Return to My Bookings and try again.",
                    request.getContextPath() + "/myBookings");
            return;
        }

        if (!"UPI".equals(paymentMethod)
                && !"Card".equals(paymentMethod)
                && !"Cash".equals(paymentMethod)) {
            showMessage(response, "Invalid Payment Method",
                    "Please select UPI, Card, or Cash.",
                    request.getContextPath() + "/payment?booking_id=" + bookingId);
            return;
        }

        String bookingSql = """
            SELECT b.booking_id, b.booking_status, r.price
            FROM bookings b
            JOIN customers c ON b.customer_id = c.customer_id
            JOIN rooms r ON b.room_id = r.room_id
            WHERE b.booking_id = ?
              AND c.user_id = ?
            """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double amount;
                String bookingStatus;

                try (PreparedStatement ps =
                             con.prepareStatement(bookingSql)) {
                    ps.setInt(1, bookingId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            showMessage(response, "Booking Not Found",
                                    "This booking does not exist or does not belong to your account.",
                                    request.getContextPath() + "/myBookings");
                            return;
                        }

                        amount = rs.getDouble("price");
                        bookingStatus = rs.getString("booking_status");
                    }
                }

                if ("Cancelled".equalsIgnoreCase(bookingStatus)) {
                    con.rollback();
                    showMessage(response, "Booking Cancelled",
                            "Payment cannot be recorded for a cancelled booking.",
                            request.getContextPath() + "/myBookings");
                    return;
                }

                String checkPaymentSql = """
                    SELECT payment_id
                    FROM payments
                    WHERE booking_id = ?
                      AND payment_status = 'Paid'
                    LIMIT 1
                    """;

                try (PreparedStatement ps =
                             con.prepareStatement(checkPaymentSql)) {
                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            showMessage(response, "Payment Already Completed",
                                    "This booking already has a Paid payment record.",
                                    request.getContextPath() + "/myBookings");
                            return;
                        }
                    }
                }

                String insertSql = """
                    INSERT INTO payments
                        (booking_id, amount, payment_date,
                         payment_method, payment_status)
                    VALUES (?, ?, CURDATE(), ?, 'Paid')
                    """;

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {
                    ps.setInt(1, bookingId);
                    ps.setDouble(2, amount);
                    ps.setString(3, paymentMethod);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Payment record was not inserted.");
                    }
                }

                con.commit();

                showMessage(response, "Payment Successful",
                        "Payment was recorded for Booking ID "
                                + bookingId + ". Amount: Rs. "
                                + MONEY.format(amount)
                                + ". Method: " + paymentMethod + ".",
                        request.getContextPath() + "/myBookings");

            } catch (Exception e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    log("Payment rollback failed", rollbackError);
                }
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException resetError) {
                    log("Could not reset database connection", resetError);
                }
            }

        } catch (Exception e) {
            log("Unable to save payment for booking " + bookingId, e);
            showMessage(response, "Payment Error",
                    "Payment could not be saved. Check the Tomcat log for details.",
                    request.getContextPath() + "/payment?booking_id=" + bookingId);
        }
    }

    // ============================================================
    // SIMPLE HTML MESSAGE PAGE
    // ============================================================

    private void showMessage(
            HttpServletResponse response,
            String title,
            String message,
            String backUrl) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport"
                      content="width=device-width, initial-scale=1.0">
                <title>Stay Smart</title>
                <style>
                    body {
                        margin: 0;
                        min-height: 100vh;
                        display: flex;
                        justify-content: center;
                        align-items: center;
                        padding: 20px;
                        background: linear-gradient(135deg, #667eea, #764ba2);
                        font-family: Arial, sans-serif;
                    }
                    .box {
                        background: white;
                        width: 440px;
                        max-width: 100%;
                        padding: 32px;
                        border-radius: 16px;
                        text-align: center;
                        box-shadow: 0 10px 40px rgba(0,0,0,.2);
                    }
                    h1 { color: #182848; }
                    p { color: #444; line-height: 1.6; }
                    a {
                        display: inline-block;
                        margin-top: 16px;
                        padding: 12px 22px;
                        border-radius: 8px;
                        background: #182848;
                        color: white;
                        text-decoration: none;
                    }
                </style>
            </head>
            <body>
                <main class="box">
            """);

        out.println("<h1>" + escapeHtml(title) + "</h1>");
        out.println("<p>" + escapeHtml(message) + "</p>");
        out.println("<a href=\"" + escapeHtml(backUrl) + "\">Continue</a>");

        out.println("""
                </main>
            </body>
            </html>
            """);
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

