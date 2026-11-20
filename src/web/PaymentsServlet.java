
package web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;



@WebServlet("/payments")
public class PaymentsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user_id") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        int userId;

        try {
            userId = Integer.parseInt(
                    session.getAttribute("user_id").toString());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        String sql =
            "SELECT p.payment_id, p.booking_id, p.amount, " +
            "p.payment_date, p.payment_method, p.payment_status, " +
            "h.hotel_name, h.location, r.room_number, r.room_type " +
            "FROM payments p " +
            "JOIN bookings b ON p.booking_id = b.booking_id " +
            "JOIN customers c ON b.customer_id = c.customer_id " +
            "JOIN rooms r ON b.room_id = r.room_id " +
            "JOIN hotels h ON r.hotel_id = h.hotel_id " +
            "WHERE c.user_id = ? " +
            "ORDER BY p.payment_id DESC";

        NumberFormat currency =
                NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        try (PrintWriter out = response.getWriter()) {

            out.println("<!DOCTYPE html>");
            out.println("<html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Payment History - Stay Smart</title>");

            out.println("<style>");
            out.println("*{box-sizing:border-box}");
            out.println("body{margin:0;font-family:Arial,sans-serif;background:#f1f5f9;color:#1e293b}");
            out.println(".header{background:#0f172a;color:white;padding:22px 7%;display:flex;justify-content:space-between;align-items:center;gap:15px;flex-wrap:wrap}");
            out.println(".header h2{margin:0}");
            out.println(".header a{color:white;text-decoration:none;background:#334155;padding:10px 15px;border-radius:8px}");
            out.println(".container{max-width:1100px;margin:35px auto;padding:0 18px}");
            out.println(".intro{margin-bottom:25px}");
            out.println(".intro h1{margin-bottom:8px;color:#0f172a}");
            out.println(".card{background:white;border-radius:14px;padding:22px;margin-bottom:20px;box-shadow:0 4px 15px #0000000d;border:1px solid #e2e8f0}");
            out.println(".cardtop{display:flex;justify-content:space-between;gap:12px;flex-wrap:wrap;border-bottom:1px solid #e2e8f0;padding-bottom:15px;margin-bottom:18px}");
            out.println(".grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:18px}");
            out.println(".label{font-size:12px;color:#64748b;margin-bottom:7px}");
            out.println(".value{font-weight:600;overflow-wrap:anywhere}");
            out.println(".amount{font-size:23px;color:#0f766e;font-weight:bold}");
            out.println(".status{display:inline-block;padding:7px 12px;border-radius:20px;background:#dcfce7;color:#166534;font-size:13px;font-weight:bold}");
            out.println(".empty{background:white;padding:40px 20px;text-align:center;border-radius:14px}");
            out.println(".back{display:inline-block;margin-bottom:22px;color:#2563eb;text-decoration:none;font-weight:bold}");
            out.println("@media(max-width:500px){.header{padding:18px}.container{margin:22px auto}.card{padding:16px}}");
            out.println("</style></head><body>");

            out.println("<div class='header'>");
            out.println("<h2>Stay Smart System</h2>");
            out.println("<a href='" + request.getContextPath() + "/hotels'>Dashboard</a>");
            out.println("</div>");

            out.println("<div class='container'>");
            out.println("<a class='back' href='" + request.getContextPath() + "/hotels'>&larr; Back to Dashboard</a>");
            out.println("<div class='intro'>");
            out.println("<h1>Payment History</h1>");
            out.println("<p>View your hotel booking payment details.</p>");
            out.println("</div>");

            boolean found = false;

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        found = true;

                        out.println("<div class='card'>");
                        out.println("<div class='cardtop'>");
                        out.println("<div><div class='label'>Payment ID</div>");
                        out.println("<div class='value'>#" +
                                rs.getInt("payment_id") + "</div></div>");

                        out.println("<div><div class='label'>Booking ID</div>");
                        out.println("<div class='value'>#" +
                                rs.getInt("booking_id") + "</div></div>");

                        out.println("<div><div class='label'>Payment Status</div>");
                        out.println("<span class='status'>" +
                                escapeHtml(rs.getString("payment_status")) +
                                "</span></div>");
                        out.println("</div>");

                        out.println("<div class='grid'>");

                        printDetail(out, "Hotel",
                                rs.getString("hotel_name"));

                        printDetail(out, "Location",
                                rs.getString("location"));

                        printDetail(out, "Room Number",
                                rs.getString("room_number"));

                        printDetail(out, "Room Type",
                                rs.getString("room_type"));

                        printDetail(out, "Payment Method",
                                rs.getString("payment_method"));

                        printDetail(out, "Payment Date",
                                String.valueOf(rs.getTimestamp("payment_date")));

                        out.println("<div><div class='label'>Amount</div>");
                        out.println("<div class='amount'>" +
                                currency.format(rs.getBigDecimal("amount")) +
                                "</div></div>");

                        out.println("</div></div>");
                    }
                }

            } catch (SQLException e) {
                log("Error loading payment history", e);

                out.println("<div class='empty'>");
                out.println("<h3>Unable to load payments</h3>");
                out.println("<p>Please check the database connection and table names.</p>");
                out.println("</div>");
            }

            if (!found) {
                out.println("<div class='empty'>");
                out.println("<h2>No Payment Records Yet</h2>");
                out.println("<p>Your payment history will appear here after a payment is recorded.</p>");
                out.println("</div>");
            }

            out.println("</div></body></html>");
        }
    }

    private void printDetail(PrintWriter out, String label, String value) {
        out.println("<div>");
        out.println("<div class='label'>" + escapeHtml(label) + "</div>");
        out.println("<div class='value'>" +
                escapeHtml(value == null ? "-" : value) + "</div>");
        out.println("</div>");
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
