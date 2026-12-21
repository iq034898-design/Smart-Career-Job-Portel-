package com.smartcareer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ApplyJobServlet")
public class ApplyJobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    /*
     * APPLY JOB CODE - idr sa change hoga:
     *  - Apply + notification workflow PortalFacade.applyAndNotify() me hai
     *  - Naya application status JobService.applyForJob() ki INSERT query me ('Pending')
     *  - Role check / redirects neeche
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ROLE CHECK CHANGE IDR SA: sirf seeker apply kar sakta hai
        HttpSession session = request.getSession(false);
        Integer seekerId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (seekerId == null || role == null || !"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        String jobIdStr = request.getParameter("jobId");
        int jobId;
        try {
            jobId = Integer.parseInt(jobIdStr);
        } catch (Exception e) {
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
            return;
        }

        String email = (String) session.getAttribute("username");
        Candidate candidate = new Candidate();
        candidate.setId(seekerId);
        candidate.setEmail(email == null ? "candidate" : email);

        try (Connection con = DBConnection.getConnection()) {
            int result = new PortalFacade().applyAndNotify(con, candidate, jobId);
            if (result == JobService.APPLY_ALREADY) {
                response.sendRedirect("seeker-dashboard.jsp?msg=already");
            } else if (result == JobService.APPLY_CLOSED) {
                response.sendRedirect("seeker-dashboard.jsp?msg=job_closed");
            } else {
                response.sendRedirect("seeker-dashboard.jsp?msg=applied");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            response.sendRedirect("seeker-dashboard.jsp?msg=already");
        } catch (Exception e) {
            PortalLogger.getInstance().log("Apply job failed", e);
            response.sendRedirect("seeker-dashboard.jsp?msg=error");
        }
    }
}
