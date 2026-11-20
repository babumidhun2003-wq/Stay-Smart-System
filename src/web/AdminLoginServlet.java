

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

@WebServlet("/adminLogin")
public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            response.sendRedirect("admin_login.html?error=empty");
            return;
        }

        String sql = """
            SELECT user_id, username, password, role
            FROM users
            WHERE username = ? AND role = 'admin'
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()
                        && password.equals(rs.getString("password"))) {

                    HttpSession session = request.getSession(true);
                    session.setAttribute("adminLoggedIn", true);
                    session.setAttribute("adminUsername",
                            rs.getString("username"));
                    session.setAttribute("adminUserId",
                            rs.getInt("user_id"));

                    response.sendRedirect("adminDashboard");
                } else {
                    response.sendRedirect(
                            "admin_login.html?error=invalid");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(
                    "admin_login.html?error=database");
        }
    }
}
