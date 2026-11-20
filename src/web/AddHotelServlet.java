package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.UUID;

@WebServlet("/addHotel")
@MultipartConfig
public class AddHotelServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String contact = request.getParameter("contact");
        String location = request.getParameter("location");

        Part photoPart = request.getPart("photo");

        if (name == null || name.trim().isEmpty()
                || contact == null || contact.trim().isEmpty()
                || location == null || location.trim().isEmpty()
                || photoPart == null
                || photoPart.getSize() == 0) {

            response.sendRedirect("add_hotel.html?error=empty");
            return;
        }

        // Create hotel image folder
        String uploadPath = getServletContext()
                .getRealPath("/images/hotels");

        Path uploadDir = Paths.get(uploadPath);

        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Get original file extension
        String originalName = Paths.get(
                photoPart.getSubmittedFileName()
        ).getFileName().toString();

        String extension = "";

        int dot = originalName.lastIndexOf(".");

        if (dot >= 0) {
            extension = originalName.substring(dot);
        }

        // Create unique image name
        String fileName = UUID.randomUUID().toString() + extension;

        Path filePath = uploadDir.resolve(fileName);

        // Save image
        try (InputStream input = photoPart.getInputStream()) {
           Files.copy(input, filePath);
        }

        // Path stored in MySQL
        String photoPath =
                "images/hotels/" + fileName;

        String sql = """
            INSERT INTO hotels
            (hotel_name, location, contact, hotel_photo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setString(2, location.trim());
            ps.setString(3, contact.trim());
            ps.setString(4, photoPath);

            int rows = ps.executeUpdate();

            System.out.println(
                "Hotel inserted: " + rows
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                "add_hotel.html?error=database"
            );

            return;
        }

        response.sendRedirect(
    "adminDashboard?hotel=success"
);
    }
}