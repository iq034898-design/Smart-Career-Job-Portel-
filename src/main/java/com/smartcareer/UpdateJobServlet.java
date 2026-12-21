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
 * UPDATE JOB CODE (FR-02) - idr sa change hoga:
 *  - Job ke fields neeche form se aate hain (edit-job.jsp)
 *  - UPDATE query me WHERE employer_id bhi hai taka employer sirf apni job edit kare
 */
@WebServlet("/UpdateJobServlet")
public class UpdateJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // ROLE CHECK - sirf employer job update kar sakta hai
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        int jobId;
        try {
            jobId = Integer.parseInt(request.getParameter("id"));
        } catch (Exception e) {
            response.sendRedirect("employer-dashboard.jsp?error=missing");
            return;
        }

        String title = trim(request.getParameter("title"));
        String company = trim(request.getParameter("company"));
        String location = trim(request.getParameter("location"));
        String salary = trim(request.getParameter("salary"));
        String description = trim(request.getParameter("description"));
        String skillsRequired = trim(request.getParameter("skills_required"));

        if (title.isEmpty() || company.isEmpty() || location.isEmpty() || salary.isEmpty() || description.isEmpty()) {
            response.sendRedirect("edit-job.jsp?id=" + jobId + "&error=missing");
            return;
        }

        // UPDATE QUERY - idr sa fields/columns change honge
        String sql = "UPDATE jobs SET title = ?, company = ?, location = ?, description = ?, "
                   + "salary = ?, skills_required = ? WHERE id = ? AND employer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, company);
            ps.setString(3, location);
            ps.setString(4, description);
            ps.setString(5, salary);
            ps.setString(6, skillsRequired.isEmpty() ? null : skillsRequired);
            ps.setInt(7, jobId);
            ps.setInt(8, employerId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                PortalLogger.getInstance().log("Job updated: id=" + jobId + " by employer=" + employerId);
                response.sendRedirect("employer-dashboard.jsp?msg=job_updated");
            } else {
                response.sendRedirect("employer-dashboard.jsp?error=missing");
            }

        } catch (Exception e) {
            PortalLogger.getInstance().log("Job update failed for id=" + jobId, e);
            response.sendRedirect("employer-dashboard.jsp?error=exception");
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
