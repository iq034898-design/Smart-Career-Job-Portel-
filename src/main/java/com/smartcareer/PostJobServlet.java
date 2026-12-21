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
 * POST JOB CODE - idr sa change hoga:
 *  - Job ke fields (title/company/location/salary/description) neeche form se aate hain
 *  - Naya job 'Active' status ke sath insert hota hai (SQL me change idr sa)
 */
@WebServlet("/PostJobServlet")
public class PostJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // ROLE CHECK - sirf employer job post kar sakta hai
        HttpSession session = request.getSession(false);
        Integer employerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (employerId == null || role == null || !"employer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        // JOB KE FIELDS CHANGE IDR SA (JSP form ke input names se match karein)
        String title = trim(request.getParameter("title"));
        String company = trim(request.getParameter("company"));
        String location = trim(request.getParameter("location"));
        String salary = trim(request.getParameter("salary"));
        String description = trim(request.getParameter("description"));
        // REQUIRED SKILLS (FR-07 recommendation matching) - idr sa naya field
        String skillsRequired = trim(request.getParameter("skills_required"));

        if (title.isEmpty() || company.isEmpty() || location.isEmpty() || salary.isEmpty() || description.isEmpty()) {
            response.sendRedirect("employer-dashboard.jsp?error=missing");
            return;
        }

        // INSERT QUERY / DEFAULT STATUS CHANGE IDR SA ('Active')
        String sql = "INSERT INTO jobs (employer_id, title, company, location, description, salary, skills_required, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Active')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employerId);
            ps.setString(2, title);
            ps.setString(3, company);
            ps.setString(4, location);
            ps.setString(5, description);
            ps.setString(6, salary);
            ps.setString(7, skillsRequired.isEmpty() ? null : skillsRequired);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                response.sendRedirect("employer-dashboard.jsp?msg=job_posted");
            } else {
                response.sendRedirect("employer-dashboard.jsp?error=failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("employer-dashboard.jsp?error=exception");
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
