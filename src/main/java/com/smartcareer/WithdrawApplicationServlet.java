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

/*
 * NEW FEATURE - APPLICATION WITHDRAW (seeker dashboard ka naya button)
 * CHANGE GUIDE:
 *   - Sirf seeker apni hi application withdraw kar sakta hai (ownership check SQL me)
 *   - Withdraw sirf tab allowed hai jab status 'Pending' ho
 *   - Delete hone par record job_applications table se hat jata hai
 *   - Status rule change karna ho to neeche SQL ki condition badlein
 */
@WebServlet("/WithdrawApplicationServlet")
public class WithdrawApplicationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ROLE CHECK - sirf seeker
        HttpSession session = request.getSession(false);
        Integer seekerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (seekerId == null || role == null || !"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        int applicationId;
        try {
            applicationId = Integer.parseInt(Validation.trim(request.getParameter("id")));
        } catch (Exception e) {
            response.sendRedirect("seeker-dashboard.jsp?msg=withdraw_error#applications");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            // OWNERSHIP + STATUS CHECK: ye application isi seeker ki hai aur Pending hai?
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT id, status FROM job_applications WHERE id = ? AND seeker_id = ?")) {
                check.setInt(1, applicationId);
                check.setInt(2, seekerId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        response.sendRedirect("seeker-dashboard.jsp?msg=withdraw_error#applications");
                        return;
                    }
                    if (!"Pending".equalsIgnoreCase(rs.getString("status"))) {
                        response.sendRedirect("seeker-dashboard.jsp?msg=withdraw_locked#applications");
                        return;
                    }
                }
            }

            // DELETE QUERY - idr sa change hoga (records database se remove hote hain)
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM job_applications WHERE id = ? AND seeker_id = ? AND status = 'Pending'")) {
                ps.setInt(1, applicationId);
                ps.setInt(2, seekerId);
                int rows = ps.executeUpdate();
                response.sendRedirect("seeker-dashboard.jsp?msg=" + (rows > 0 ? "withdrawn" : "withdraw_locked") + "#applications");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("seeker-dashboard.jsp?msg=withdraw_error#applications");
        }
    }
}
