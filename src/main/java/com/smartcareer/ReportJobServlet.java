package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/*
 * Seeker job ko report/flag karta hai.
 * REPORT KE RULES - idr sa change hoga:
 *   - Sirf seeker report kar sakta hai (role check neeche)
 *   - Reason ki length: kam az kam 5, zyada se zyada 200 characters (neeche check)
 *   - Sirf 'Active' job report ho sakti hai (SELECT query neeche)
 * Data job_reports table me save hota hai.
 */
@WebServlet("/ReportJobServlet")
public class ReportJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (userId == null) {
            response.sendRedirect("login.html");
            return;
        }
        // CHANGE: admin dashboard remove hone ki wajah se admin redirect hata diya
        if (!"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        int jobId;
        try {
            jobId = Integer.parseInt(Validation.trim(request.getParameter("jobId")));
        } catch (NumberFormatException e) {
            response.sendRedirect("seeker-dashboard.jsp?msg=report_error#jobs");
            return;
        }

        // PERFORMANCE / RULES CHANGE IDR SA: report reason ki min-max length
        String reason = Validation.trim(request.getParameter("reason"));
        if (reason.length() < 5 || reason.length() > 200) {
            response.sendRedirect("seeker-dashboard.jsp?msg=report_reason#jobs");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT id FROM jobs WHERE id = ? AND status = 'Active'")) {
                check.setInt(1, jobId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        response.sendRedirect("seeker-dashboard.jsp?msg=report_job_closed#jobs");
                        return;
                    }
                }
            }

            // REPORT INSERT CHANGE IDR SA (naya column add karna ho yahan)
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO job_reports (job_id, reporter_id, reason) VALUES (?, ?, ?)")) {
                ps.setInt(1, jobId);
                ps.setInt(2, userId);
                ps.setString(3, reason);
                ps.executeUpdate();
            }

            response.sendRedirect("seeker-dashboard.jsp?msg=reported#jobs");

        } catch (SQLIntegrityConstraintViolationException e) {
            response.sendRedirect("seeker-dashboard.jsp?msg=report_exists#jobs");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("seeker-dashboard.jsp?msg=report_error#jobs");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("seeker-dashboard.jsp#jobs");
    }
}
