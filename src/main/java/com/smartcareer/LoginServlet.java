package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // LOGIN CODE - idr sa change hoga:
    //  - Login ka SQL query (username/password check) line 46 ke qareeb
    //  - Role ke hisab se dashboard redirect line 70 ke qareeb
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null
                || username.trim().isEmpty() || password.trim().isEmpty()) {
            response.sendRedirect("login.html?error=missing");
            return;
        }

        username = username.trim().toLowerCase();

        // INPUT VALIDATION: email ke bagair login nahi hoga.
        // Number ya invalid email daalne par yahan se error redirect hota hai.
        if (!Validation.isValidEmail(username)) {
            response.sendRedirect("login.html?error=invalid_email");
            return;
        }

        String sql = "SELECT id, username, role FROM user WHERE username = ? AND password = ?";
        // NOTE: password plain text me store/compare hota hai (semester demo ke liye).
        // Real project me yahan password hashing (BCrypt) use hoti hai - change idr sa hoga.

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String role = rs.getString("role");
                    String dbUsername = rs.getString("username");

                    // CHANGE: ADMIN DASHBOARD REMOVED - admin role wale accounts login nahi kar sakte.
                    if (role != null && "admin".equalsIgnoreCase(role.trim())) {
                        response.sendRedirect("login.html?error=admin_removed");
                        return;
                    }

                    // ROLE YAHAN SET HOTA HAI: sirf employer / seeker
                    if (role != null && "employer".equalsIgnoreCase(role.trim())) {
                        role = "employer";
                    } else {
                        role = "seeker";
                    }

                    HttpSession session = request.getSession(true);
                    session.setAttribute("userid", userId);
                    session.setAttribute("role", role);
                    session.setAttribute("username", dbUsername);

                    // ROLE KE HISAB SE DASHBOARD: sirf 2 dashboards bache hain
                    if ("employer".equals(role)) {
                        response.sendRedirect("employer-dashboard.jsp");
                    } else {
                        response.sendRedirect("seeker-dashboard.jsp");
                    }
                } else {
                    response.sendRedirect("login.html?error=invalid");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?error=exception");
        }
    }
}
