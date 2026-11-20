
package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/adminDashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !Boolean.TRUE.equals(session.getAttribute("adminLoggedIn"))) {
            response.sendRedirect("admin_login.html");
            return;
        }

        List<Map<String, Object>> hotels = new ArrayList<>();

        String sql = """
            SELECT h.hotel_id, h.hotel_name, h.location,
                   h.contact, h.hotel_photo,
                   r.room_id, r.room_number, r.room_type,
                   r.price, r.availability, r.photo AS room_photo
            FROM hotels h
            LEFT JOIN rooms r ON h.hotel_id = r.hotel_id
            ORDER BY h.hotel_id, r.room_id
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Could not connect to MySQL.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                Map<String, Object> currentHotel = null;
                List<Map<String, Object>> currentRooms = null;
                int previousHotelId = -1;

                while (rs.next()) {
                    int hotelId = rs.getInt("hotel_id");

                    if (hotelId != previousHotelId) {
                        currentHotel = new LinkedHashMap<>();
                        currentRooms = new ArrayList<>();

                        currentHotel.put("hotel_id", hotelId);
                        currentHotel.put("hotel_name", rs.getString("hotel_name"));
                        currentHotel.put("location", rs.getString("location"));
                        currentHotel.put("contact", rs.getString("contact"));
                        currentHotel.put("hotel_photo", rs.getString("hotel_photo"));
                        currentHotel.put("rooms", currentRooms);

                        hotels.add(currentHotel);
                        previousHotelId = hotelId;
                    }

                    int roomId = rs.getInt("room_id");

                    if (!rs.wasNull()) {
                        Map<String, Object> room = new LinkedHashMap<>();
                        room.put("room_id", roomId);
                        room.put("room_number", rs.getString("room_number"));
                        room.put("room_type", rs.getString("room_type"));
                        room.put("price", rs.getBigDecimal("price"));
                        room.put("availability", rs.getString("availability"));
                        room.put("photo", rs.getString("room_photo"));

                        currentRooms.add(room);
                    }
                }
            }

        } catch (Exception e) {
            throw new ServletException("Unable to load hotel and room data.", e);
        }
        System.out.println("Hotels loaded in admin dashboard: " + hotels.size());
System.out.println("Hotel data: " + hotels);

        request.setAttribute("hotels", hotels);
        request.getRequestDispatcher("/admin_dashboard.jsp")
               .forward(request, response);
    }
}
