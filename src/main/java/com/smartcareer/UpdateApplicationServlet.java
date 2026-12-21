package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Set;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/*
 * APPLICATION STATUS UPDATE - idr sa change hoga:
 *  - ALLOWED STATUSES yahan: Pending / Shortlisted / Rejected (neeche ALLOWED set)
 *  - Naya status (jaise 'Hired') add karna ho to set me add karein
 *  - Employer sirf apni job ki applications update kar sakta hai
 */
@WebServlet("/UpdateApplicationServlet")
public class UpdateApplicationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    // STATUS LIST CHANGE IDR SA (dropdown JSP me bhi yehi statuses hain)
    private static final Set<String> ALLOWED = Set.of("Pending", "Shortlisted", "Rejected");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ROLE CHECK - sirf employer status update kar sakta hai
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        String status = request.getParameter("status");
        int applicationId;
        try {
            applicationId = Integer.parseInt(request.getParameter("id"));
        } catch (Exception e) {
            response.sendRedirect("employer-dashboard.jsp?error=exception");
            return;
        }

        if (status == null || !ALLOWED.contains(status)) {
            response.sendRedirect("employer-dashboard.jsp?error=exception");
            return;
        }

        // UPDATE QUERY CHANGE IDR SA (ownership check join se hota hai)
        String sql = "UPDATE job_applications a JOIN jobs j ON a.job_id = j.id "
                   + "SET a.status = ? WHERE a.id = ? AND j.employer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);
            ps.setInt(3, employerId);
            ps.executeUpdate();

            response.sendRedirect("employer-dashboard.jsp?msg=status");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("employer-dashboard.jsp?error=exception");
        }
    }
}
