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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/hotels")
public class HotelServlet extends HttpServlet {

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("login.html?error=unauthorized");
            return;
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        List<Map<String, Object>> hotels =
                new ArrayList<>();
        String sql = """
            SELECT
                h.hotel_id,
                h.hotel_name,
                h.location,
                h.contact,
                h.hotel_photo,

                r.room_id,
                r.room_number,
                r.room_type,
                r.price,
                r.availability,
                r.photo AS room_photo

            FROM hotels h

            LEFT JOIN rooms r
                ON h.hotel_id = r.hotel_id

            ORDER BY h.hotel_id, r.room_id
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            Map<Integer, Map<String, Object>> hotelMap =
                    new HashMap<>();

            while (rs.next()) {

                int hotelId =
                        rs.getInt("hotel_id");

                Map<String, Object> hotel =
                        hotelMap.get(hotelId);

                // Create hotel only once
                if (hotel == null) {

                    hotel = new HashMap<>();

                    hotel.put(
                            "hotel_id",
                            hotelId
                    );

                    hotel.put(
                            "hotel_name",
                            rs.getString("hotel_name")
                    );

                    hotel.put(
                            "location",
                            rs.getString("location")
                    );

                    hotel.put(
                            "contact",
                            rs.getString("contact")
                    );

                    hotel.put(
                            "hotel_photo",
                            rs.getString("hotel_photo")
                    );

                    hotel.put(
                            "rooms",
                            new ArrayList<Map<String, Object>>()
                    );

                    hotelMap.put(
                            hotelId,
                            hotel
                    );
                }

                // Check whether this hotel has a room
                int roomId =
        rs.getInt("room_id");

System.out.println(
    "ROOM FOUND: hotel="
    + rs.getInt("hotel_id")
    + ", room="
    + roomId
);

if (!rs.wasNull()) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> rooms =
                            (List<Map<String, Object>>)
                                    hotel.get("rooms");

                    Map<String, Object> room =
                            new HashMap<>();

                    room.put(
                            "room_id",
                            roomId
                    );

                    room.put(
                            "room_number",
                            rs.getString("room_number")
                    );

                    room.put(
                            "room_type",
                            rs.getString("room_type")
                    );

                    room.put(
                            "price",
                            rs.getDouble("price")
                    );

                    room.put(
                            "availability",
                            rs.getInt("availability")
                    );

                    room.put(
                            "photo",
                            rs.getString("room_photo")
                    );

                    rooms.add(room);
                }
            }

            hotels.addAll(
                    hotelMap.values()
            );

            request.setAttribute(
                    "hotels",
                    hotels
            );
            System.out.println("FORWARDING TO NEW DASHBOARD.JSP");

            request.getRequestDispatcher(
                    "dashboard.jsp"
            ).forward(
                    request,
                    response
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "login.html?error=database"
            );
        }
    }
}