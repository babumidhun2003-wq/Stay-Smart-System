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

@WebServlet("/bookRoom")
public class BookRoomServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null) {

            response.sendRedirect("login.html");
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String roomId = request.getParameter("room_id");

        if (roomId == null || roomId.trim().isEmpty()) {
            response.sendRedirect("hotels");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Book Room - Stay Smart</title>

                <style>
                    body {
                        font-family: Arial, sans-serif;
                        background: #f4f7fb;
                        margin: 0;
                        padding: 40px;
                    }

                    .booking-box {
                        width: 450px;
                        max-width: 90%;
                        margin: 40px auto;
                        background: white;
                        padding: 30px;
                        border-radius: 15px;
                        box-shadow: 0 5px 20px rgba(0,0,0,0.12);
                    }

                    h1 {
                        text-align: center;
                        color: #12355b;
                    }

                    label {
                        display: block;
                        margin-top: 18px;
                        margin-bottom: 7px;
                        font-weight: bold;
                    }

                    input {
                        width: 100%;
                        padding: 12px;
                        box-sizing: border-box;
                        border: 1px solid #ccc;
                        border-radius: 7px;
                    }

                    button {
                        width: 100%;
                        margin-top: 25px;
                        padding: 13px;
                        border: none;
                        border-radius: 8px;
                        background: #1e88e5;
                        color: white;
                        font-size: 16px;
                        font-weight: bold;
                        cursor: pointer;
                    }

                    button:hover {
                        background: #12355b;
                    }

                    .room-id {
                        text-align: center;
                        color: #666;
                    }

                    .back {
                        display: block;
                        text-align: center;
                        margin-top: 20px;
                        color: #1e88e5;
                        text-decoration: none;
                    }
                </style>
            </head>

            <body>

                <div class="booking-box">

                    <h1>Book Your Room</h1>

                    <p class="room-id">
                        Room ID: """);

        out.println(roomId);

        out.println("""
                    </p>

                    <form method="post" action="bookRoom">

                        <input
                            type="hidden"
                            name="room_id"
                            value="ROOM_ID">

                        <label>Check-in Date</label>

                        <input
                            type="date"
                            name="check_in"
                            required>

                        <label>Check-out Date</label>

                        <input
                            type="date"
                            name="check_out"
                            required>

                        <button type="submit">
                            Confirm Booking
                        </button>

                    </form>

                    <a class="back" href="hotels">
                        ← Back to Hotels
                    </a>

                </div>

            </body>
            </html>
            """.replace("ROOM_ID", roomId));
    }


    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("user_id") == null) {

            response.sendRedirect("login.html");
            return;
        }

        int userId =
                (Integer) session.getAttribute("user_id");

        int roomId =
                Integer.parseInt(
                        request.getParameter("room_id"));

        String checkIn =
                request.getParameter("check_in");

        String checkOut =
                request.getParameter("check_out");


        if (checkIn == null ||
            checkOut == null ||
            checkIn.isEmpty() ||
            checkOut.isEmpty()) {

            response.sendRedirect(
                    "bookRoom?room_id=" + roomId);

            return;
        }


        try (Connection con =
                     DBConnection.getConnection()) {


            // Find customer_id using logged-in user_id
            String customerSql =
                    "SELECT customer_id " +
                    "FROM customers " +
                    "WHERE user_id = ?";


            int customerId;


            try (PreparedStatement ps =
                         con.prepareStatement(customerSql)) {

                ps.setInt(1, userId);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (!rs.next()) {

                        response.sendRedirect(
                                "login.html");

                        return;
                    }

                    customerId =
                            rs.getInt("customer_id");
                }
            }


            // Check room availability
            String roomSql =
                    "SELECT availability " +
                    "FROM rooms " +
                    "WHERE room_id = ?";


            try (PreparedStatement ps =
                         con.prepareStatement(roomSql)) {

                ps.setInt(1, roomId);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (!rs.next()) {

                        response.sendRedirect(
                                "hotels");

                        return;
                    }

                    int availability =
                            rs.getInt("availability");

                    if (availability != 1) {

                        response.setContentType(
                                "text/html;charset=UTF-8");

                        PrintWriter out =
                                response.getWriter();

                        out.println("""
                            <h2 style="text-align:center;
                            color:red;">
                            This room is not available.
                            </h2>

                            <p style="text-align:center;">
                            <a href="hotels">
                            Back to Hotels
                            </a>
                            </p>
                            """);

                        return;
                    }
                }
            }


            // Check whether room is already booked
            String bookingCheckSql =
                    "SELECT booking_id " +
                    "FROM bookings " +
                    "WHERE room_id = ? " +
                    "AND booking_status IN " +
                    "('Booked','Checked In') " +
                    "AND check_in < ? " +
                    "AND check_out > ?";


            try (PreparedStatement ps =
                         con.prepareStatement(
                                 bookingCheckSql)) {

                ps.setInt(1, roomId);
                ps.setString(2, checkOut);
                ps.setString(3, checkIn);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (rs.next()) {

                        response.setContentType(
                                "text/html;charset=UTF-8");

                        PrintWriter out =
                                response.getWriter();

                        out.println("""
                            <h2 style="text-align:center;
                            color:red;">
                            Room is already booked
                            for the selected dates.
                            </h2>

                            <p style="text-align:center;">
                            <a href="hotels">
                            Back to Hotels
                            </a>
                            </p>
                            """);

                        return;
                    }
                }
            }


            // Insert booking
            String insertSql =
                    "INSERT INTO bookings " +
                    "(customer_id, room_id, " +
                    "check_in, check_out, " +
                    "booking_status) " +
                    "VALUES (?, ?, ?, ?, 'Booked')";


            try (PreparedStatement ps =
                         con.prepareStatement(insertSql)) {

                ps.setInt(1, customerId);
                ps.setInt(2, roomId);
                ps.setString(3, checkIn);
                ps.setString(4, checkOut);

                ps.executeUpdate();
            }


            // Mark room as unavailable
            String updateRoomSql =
                    "UPDATE rooms " +
                    "SET availability = 0 " +
                    "WHERE room_id = ?";


            try (PreparedStatement ps =
                         con.prepareStatement(updateRoomSql)) {

                ps.setInt(1, roomId);

                ps.executeUpdate();
            }


            response.setContentType(
                    "text/html;charset=UTF-8");

            PrintWriter out =
                    response.getWriter();

            out.println("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Booking Confirmed</title>
                </head>

                <body style="
                    font-family: Arial;
                    background:#f4f7fb;
                    text-align:center;
                    padding-top:80px;
                ">

                    <div style="
                        background:white;
                        width:450px;
                        max-width:90%;
                        margin:auto;
                        padding:35px;
                        border-radius:15px;
                        box-shadow:
                        0 5px 20px
                        rgba(0,0,0,0.12);
                    ">

                        <h1 style="color:#198754;">
                            Booking Confirmed!
                        </h1>

                        <p>
                            Your room has been booked successfully.
                        </p>

                        <p>
                            <b>Booking Status:</b> Booked
                        </p>

                        <a href="hotels"
                           style="
                           display:inline-block;
                           margin-top:20px;
                           padding:12px 25px;
                           background:#1e88e5;
                           color:white;
                           text-decoration:none;
                           border-radius:8px;
                           ">
                            Back to Hotels
                        </a>

                    </div>

                </body>
                </html>
                """);

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "hotels?error=booking");
        }
    }
}