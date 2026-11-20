
package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        response.setContentType("text/html");

        // Server-side validation
        if (fullName == null || fullName.trim().isEmpty()) {
            response.getWriter().println("Full Name cannot be empty!");
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            response.getWriter().println("Email cannot be empty!");
            return;
        }

        if (phone == null || phone.trim().isEmpty()) {
            response.getWriter().println("Phone cannot be empty!");
            return;
        }

        if (username == null || username.trim().isEmpty()) {
            response.getWriter().println("Username cannot be empty!");
            return;
        }

        if (password == null || password.length() < 4) {
            response.getWriter().println(
                    "Password must contain at least 4 characters!"
            );
            return;
        }

        response.getWriter().println(
                "<h2>Registration Successful!</h2>"
        );
    }
}