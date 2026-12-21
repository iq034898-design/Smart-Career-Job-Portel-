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
 * EMPLOYER DELETE JOB - idr sa change hoga:
 *  - Delete SQL neeche (sirf apni job delete ho sakti hai: employer_id = ?)
 *  - Delete ke baad redirect message
 */
@WebServlet("/DeleteJobServlet")
public class DeleteJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // ROLE CHECK - sirf employer apni job delete kar sakta hai
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        String jobIdStr = request.getParameter("id");
        if (jobIdStr != null) {
            try {
                int jobId = Integer.parseInt(jobIdStr);
                // DELETE QUERY CHANGE IDR SA (ownership check: employer_id = ?)
                String sql = "DELETE FROM jobs WHERE id = ? AND employer_id = ?";
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, jobId);
                    ps.setInt(2, employerId);
                    ps.executeUpdate();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // REDIRECT / MESSAGE CHANGE IDR SA
        response.sendRedirect("employer-dashboard.jsp?msg=deleted");
    }
}