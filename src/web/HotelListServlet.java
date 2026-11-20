package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/hotelList")
public class HotelListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        StringBuilder options = new StringBuilder();

        String sql = """
            SELECT hotel_id, hotel_name, location
            FROM hotels
            ORDER BY hotel_id DESC
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new ServletException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("hotel_id");
                    String name = rs.getString("hotel_name");
                    String location = rs.getString("location");

                    options.append("<option value=\"")
                           .append(id)
                           .append("\">")
                           .append(escape(name))
                           .append(" - ")
                           .append(escape(location))
                           .append("</option>");
                }
            }

            request.setAttribute("hotelOptions", options.toString());

            request.getRequestDispatcher("/add_room.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Unable to load hotels.", e);
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}