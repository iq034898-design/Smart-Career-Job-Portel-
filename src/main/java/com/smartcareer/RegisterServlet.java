package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * REGISTER CODE - idr sa change hoga:
 *   - Password ki strength Validation.java me hai (min 8 + upper/lower/number/special)
 *   - Role options: sirf seeker / employer (CHANGE: admin option remove kar diya gaya)
 *   - INSERT queries neeche (user table + seeker_profile)
 */
@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = Validation.trim(request.getParameter("fullname"));
        String email = Validation.trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        String roleParam = Validation.trim(request.getParameter("role"));

        // INPUT VALIDATION - register ke rules yahan se change hote hain:
        // 1) full name zaroori   2) sirf valid email chalega (number/name se register nahi hota)
        // 3) strong password: 8+ chars + uppercase + lowercase + number + special char
        //    (asli rule Validation.java me hai)
        if (fullName.isEmpty() || email.isEmpty() || password == null || password.trim().isEmpty()) {
            response.sendRedirect("register.html?error=missing");
            return;
        }
        if (!Validation.isValidEmail(email)) {
            response.sendRedirect("register.html?error=invalid_email");
            return;
        }
        if (!Validation.isValidPassword(password)) {
            response.sendRedirect("register.html?error=weak_password");
            return;
        }

        // ROLE SET KARNE KI JAGAH - sirf seeker / employer
        // CHANGE: admin role hata diya, is liye koi bhi aur value aaye to seeker ban jata hai
        String role;
        if ("employer".equalsIgnoreCase(roleParam)) {
            role = "employer";
        } else {
            role = "seeker";
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement check = con.prepareStatement("SELECT id FROM user WHERE username = ?")) {
                check.setString(1, email);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        response.sendRedirect("register.html?error=exists");
                        return;
                    }
                }
            }

            int userId;
            String insertSql = "INSERT INTO user (username, password, role) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, email);
                ps.setString(2, password);
                ps.setString(3, role);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        response.sendRedirect("register.html?error=server");
                        return;
                    }
                    userId = keys.getInt(1);
                }
            }

            if ("seeker".equals(role)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO seeker_profile (user_id, full_name) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE full_name = VALUES(full_name)")) {
                    ps.setInt(1, userId);
                    ps.setString(2, fullName);
                    ps.executeUpdate();
                }
            }

            response.sendRedirect("login.html?registered=1");

        } catch (SQLIntegrityConstraintViolationException e) {
            response.sendRedirect("register.html?error=exists");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("register.html?error=server");
        }
    }
}
