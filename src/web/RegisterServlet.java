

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
import java.sql.SQLException;
import java.sql.Statement;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.html");
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            response.sendRedirect("register.html?error=empty");
            return;
        }

        fullName = fullName.trim();
        email = email.trim();
        phone = phone.trim();
        username = username.trim();

        if (!email.contains("@")) {
            response.sendRedirect("register.html?error=email");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            response.sendRedirect("register.html?error=phone");
            return;
        }

        if (username.length() < 4) {
            response.sendRedirect("register.html?error=username");
            return;
        }

        if (password.length() < 6) {
            response.sendRedirect("register.html?error=password");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Check username in both tables
                String checkSql =
                    "SELECT username FROM users WHERE username = ? " +
                    "UNION " +
                    "SELECT username FROM customers WHERE username = ?";

                try (PreparedStatement ps =
                         con.prepareStatement(checkSql)) {
                    ps.setString(1, username);
                    ps.setString(2, username);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            response.sendRedirect(
                                "register.html?error=username_exists");
                            return;
                        }
                    }
                }

                // Create login account first
                int userId;

                String userSql =
                    "INSERT INTO users (username, password, role) " +
                    "VALUES (?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(
                        userSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, username);
                    ps.setString(2, password);
                    ps.setString(3, "customer");
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                "User ID was not generated");
                        }
                        userId = keys.getInt(1);
                    }
                }

                // Create customer profile linked to that account
                String customerSql =
                    "INSERT INTO customers " +
                    "(user_id, full_name, email, phone, username, password) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps =
                         con.prepareStatement(customerSql)) {

                    ps.setInt(1, userId);
                    ps.setString(2, fullName);
                    ps.setString(3, email);
                    ps.setString(4, phone);
                    ps.setString(5, username);
                    ps.setString(6, password);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

            response.sendRedirect("login.html?registered=success");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("register.html?error=database");
        }
    }
}
