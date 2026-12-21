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
 * RESUME BUILDER SAVE - idr sa change hoga:
 *  - Resume ke fields (fullName, email, phone, summary, education, experience, skills)
 *  - Naya field add karna ho to neeche parameter + INSERT query + setString update karein
 */
@WebServlet("/SaveResumeServlet")
public class SaveResumeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // ROLE CHECK - sirf seeker resume save kar sakta hai
        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (userId == null || role == null || !"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        // RESUME KE FIELDS CHANGE IDR SA (JSP form ke input names se match karein)
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String summary = request.getParameter("summary");
        String education = request.getParameter("education");
        String experience = request.getParameter("experience");
        String skills = request.getParameter("skills");

        // INPUT VALIDATION: full name zaroori hai; agar email di hai to valid email honi chahiye
        if (fullName == null || fullName.trim().isEmpty()) {
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
            return;
        }
        String resumeEmail = Validation.trim(email);
        if (!resumeEmail.isEmpty() && !Validation.isValidEmail(resumeEmail)) {
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
            return;
        }

        String query = "INSERT INTO seeker_resume (user_id, full_name, email, phone, summary, education, experience, skills) "
                     + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                     + "ON DUPLICATE KEY UPDATE full_name=?, email=?, phone=?, summary=?, education=?, experience=?, skills=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            ps.setString(2, fullName);
            ps.setString(3, resumeEmail);
            ps.setString(4, phone);
            ps.setString(5, summary);
            ps.setString(6, education);
            ps.setString(7, experience);
            ps.setString(8, skills);

            ps.setString(9, fullName);
            ps.setString(10, resumeEmail);
            ps.setString(11, phone);
            ps.setString(12, summary);
            ps.setString(13, education);
            ps.setString(14, experience);
            ps.setString(15, skills);

            ps.executeUpdate();
            response.sendRedirect("seeker-dashboard.jsp?msg=resume_saved");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
        }
    }
}
