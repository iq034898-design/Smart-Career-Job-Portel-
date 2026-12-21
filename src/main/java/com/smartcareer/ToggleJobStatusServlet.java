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
 * NEW FEATURE - CLOSE / REOPEN JOB LISTING
 * CHANGE GUIDE:
 *   - Employer apni job ko Close (status = 'Closed') ya Reopen (status = 'Active') kar sakta hai
 *   - Ownership check SQL me hai: sirf apni hi job update hogi (j.employer_id = ?)
 *   - Closed job seekers ko browse list me nazar nahi aati (seeker dashboard 'Active' filter karta hai)
 *   - Status ke naam change karne ho to neeche SQL ke 'Active' / 'Closed' badlein
 */
@WebServlet("/ToggleJobStatusServlet")
public class ToggleJobStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ROLE CHECK - sirf employer
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        int jobId;
        try {
            jobId = Integer.parseInt(Validation.trim(request.getParameter("id")));
        } catch (Exception e) {
            response.sendRedirect("employer-dashboard.jsp?msg=toggle_error");
            return;
        }

        // TOGGLE QUERY: Active -> Closed, Closed -> Active (ek hi query me CASE use hua hai)
        String sql = "UPDATE jobs SET status = CASE WHEN status = 'Active' THEN 'Closed' ELSE 'Active' END "
                   + "WHERE id = ? AND employer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, employerId);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                response.sendRedirect("employer-dashboard.jsp?msg=toggle_error");
                return;
            }

            // Naya status wapas query kar ke message decide karte hain
            try (PreparedStatement q = con.prepareStatement("SELECT status FROM jobs WHERE id = ?")) {
                q.setInt(1, jobId);
                try (java.sql.ResultSet rs = q.executeQuery()) {
                    String newStatus = rs.next() ? rs.getString("status") : "";
                    response.sendRedirect("employer-dashboard.jsp?msg="
                            + ("Active".equalsIgnoreCase(newStatus) ? "reopened" : "closed"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("employer-dashboard.jsp?msg=toggle_error");
        }
    }
}
