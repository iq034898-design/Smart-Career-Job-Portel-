package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/*
 * COMPANY PROFILE SAVE - idr sa change hoga:
 *  - Company ke fields (company_name / industry / phone) neeche form se aate hain
 *  - Naya field add karna ho to parameter + SQL columns + setString update karein
 */
@WebServlet("/EmployerProfileServlet")
public class EmployerProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // ROLE CHECK - sirf employer apni company profile save kar sakta hai
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        // COMPANY PROFILE FIELDS CHANGE IDR SA (JSP form ke input names se match karein)
        String companyName = trim(request.getParameter("company_name"));
        String industry = trim(request.getParameter("industry"));
        String phone = trim(request.getParameter("phone"));

        if (companyName.isEmpty()) {
            response.sendRedirect("employer-dashboard.jsp?error=missing");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            int updated;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE employer_profile SET company_name = ?, industry = ?, phone = ? WHERE user_id = ?")) {
                ps.setString(1, companyName);
                ps.setString(2, industry);
                ps.setString(3, phone);
                ps.setInt(4, employerId);
                updated = ps.executeUpdate();
            }

            if (updated == 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO employer_profile (user_id, company_name, industry, phone) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, employerId);
                    ps.setString(2, companyName);
                    ps.setString(3, industry);
                    ps.setString(4, phone);
                    ps.executeUpdate();
                }
            }

            response.sendRedirect("employer-dashboard.jsp?msg=profile_saved");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("employer-dashboard.jsp?error=exception");
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
