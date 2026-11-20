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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("username") != null) {
            response.sendRedirect("hotels");
            return;
        }

        response.sendRedirect("login.html");
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            response.sendRedirect("login.html?error=empty");
            return;
        }

        String sql = """
            SELECT customer_id,
                   user_id,
                   full_name,
                   email,
                   phone,
                   username
            FROM customers
            WHERE username = ? AND password = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    HttpSession session = request.getSession(true);

                    int customerId = rs.getInt("customer_id");
                    int userId = rs.getInt("user_id");
                    if (rs.wasNull() || userId == 0) {
                        userId = customerId;
                    }

                    session.setAttribute("customer_id", customerId);
                    session.setAttribute("user_id", userId);
                    session.setAttribute("fullName", rs.getString("full_name"));
                    session.setAttribute("email", rs.getString("email"));
                    session.setAttribute("phone", rs.getString("phone"));
                    session.setAttribute("username", rs.getString("username"));
                    session.setAttribute("role", "customer");

                    // Open customer dashboard
                    response.sendRedirect("hotels");

                } else {

                    response.sendRedirect(
                        "login.html?error=invalid"
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                "login.html?error=database"
            );
        }
    }
}