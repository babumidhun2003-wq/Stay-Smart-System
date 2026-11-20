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
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;

@WebServlet("/addRoom")
@MultipartConfig(
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 20 * 1024 * 1024
)
public class AddRoomServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String hotelId = request.getParameter("hotel_id");
        String roomNumber = request.getParameter("room_number");
        String type = request.getParameter("type");
        String price = request.getParameter("price");
        String availability = request.getParameter("availability");

        Part photoPart = request.getPart("photo");

        if (hotelId == null || roomNumber == null
                || type == null || price == null
                || availability == null
                || photoPart == null
                || photoPart.getSize() == 0) {

            response.sendRedirect("add_room.html?error=empty");
            return;
        }

        // Create upload folder
        String uploadPath =
                getServletContext().getRealPath("/images/rooms");

        Path uploadDir = Paths.get(uploadPath);

        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Original filename
        String originalName = Paths.get(
                photoPart.getSubmittedFileName()
        ).getFileName().toString();

        // File extension
        String extension = "";

        int dot = originalName.lastIndexOf(".");

        if (dot >= 0) {
            extension = originalName.substring(dot);
        }

        // Unique filename
        String fileName =
                UUID.randomUUID().toString() + extension;

        // Full file path
        Path filePath =
                uploadDir.resolve(fileName);

        // Save image
        try (InputStream input =
                     photoPart.getInputStream()) {

            Files.copy(input, filePath);

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "add_room.html?error=photo"
            );

            return;
        }

        // Database photo path
        String photoPath =
                "images/rooms/" + fileName;

        System.out.println("================================");
        System.out.println("ROOM PHOTO");
        System.out.println("Original: " + originalName);
        System.out.println("Saved: " + fileName);
        System.out.println("DB Path: " + photoPath);
        System.out.println("================================");

        try (Connection con =
                     DBConnection.getConnection()) {

            // STEP 1: Insert room WITHOUT photo
            String insertSQL = """
                    INSERT INTO rooms
                    (
                        hotel_id,
                        room_number,
                        room_type,
                        price,
                        availability
                    )
                    VALUES (?, ?, ?, ?, ?)
                    """;

            int roomId;

            try (PreparedStatement ps =
                         con.prepareStatement(
                                 insertSQL,
                                 Statement.RETURN_GENERATED_KEYS
                         )) {

                ps.setInt(
                        1,
                        Integer.parseInt(hotelId.trim())
                );

                ps.setString(
                        2,
                        roomNumber.trim()
                );

                ps.setString(
                        3,
                        type.trim()
                );

                ps.setDouble(
                        4,
                        Double.parseDouble(price.trim())
                );

                ps.setInt(
                        5,
                        Integer.parseInt(availability.trim())
                );

                ps.executeUpdate();

                // Get generated room ID
                try (ResultSet rs =
                             ps.getGeneratedKeys()) {

                    if (!rs.next()) {

                        throw new Exception(
                                "Room ID was not generated."
                        );
                    }

                    roomId = rs.getInt(1);
                }
            }

            System.out.println(
                    "Room inserted. ID = " + roomId
            );

            // STEP 2: Explicitly update photo
            String updateSQL = """
                    UPDATE rooms
                    SET photo = ?
                    WHERE room_id = ?
                    """;

            try (PreparedStatement ps =
                         con.prepareStatement(updateSQL)) {

                ps.setString(1, photoPath);
                ps.setInt(2, roomId);

                int updated =
                        ps.executeUpdate();

                System.out.println(
                        "Photo update rows = " + updated
                );
            }

            // STEP 3: Verify photo
            String checkSQL = """
                    SELECT photo
                    FROM rooms
                    WHERE room_id = ?
                    """;

            try (PreparedStatement ps =
                         con.prepareStatement(checkSQL)) {

                ps.setInt(1, roomId);

                try (ResultSet rs =
                             ps.executeQuery()) {

                    if (rs.next()) {

                        System.out.println(
                                "PHOTO IN DATABASE = "
                                        + rs.getString("photo")
                        );
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            // Delete image if database operation fails
            try {
                Files.deleteIfExists(filePath);
            } catch (Exception ignored) {
            }

            response.sendRedirect(
                    "add_room.html?error=database"
            );

            return;
        }
response.sendRedirect("adminDashboard?room=success");
    }
}