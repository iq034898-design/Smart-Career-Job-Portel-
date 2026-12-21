package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/*
 * SEEKER PROFILE SAVE (MVC Controller use karta hai) - idr sa change hoga:
 *  - Profile ke fields (full_name / skills / education / experience) neeche form se aate hain
 *  - Naya field add karna ho to: parameter lo, Candidate.java me field add karo,
 *    CandidateController.updateCandidate() ki SQL update karo
 */
@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // ROLE CHECK - sirf seeker apna profile save kar sakta hai
        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;
        String username = (session != null) ? (String) session.getAttribute("username") : null;

        if (userId == null || role == null || !"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        // PROFILE KE FIELDS CHANGE IDR SA (form ke input names se match hone chahiye)
        String name = request.getParameter("full_name");
        String skills = request.getParameter("skills");
        String education = request.getParameter("education");
        String experience = request.getParameter("experience");

        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
            return;
        }

        Candidate candidate = new Candidate(userId, name, username, skills, education, experience);

        try (Connection con = DBConnection.getConnection()) {
            new CandidateController().updateCandidate(con, candidate);
            response.sendRedirect("seeker-dashboard.jsp?msg=profile_saved");
        } catch (Exception e) {
            PortalLogger.getInstance().log("Profile save failed", e);
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
        }
    }
}
