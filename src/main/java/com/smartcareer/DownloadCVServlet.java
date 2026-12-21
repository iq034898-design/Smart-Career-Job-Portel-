package com.smartcareer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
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
 * CV DOWNLOAD CODE - idr sa change hoga:
 *  - PERMISSION RULES: seeker sirf apni CV, employer sirf apni jobs ke applicants ki CV
 *  - UPLOAD FOLDER yahan: user.home/smartcarrier_uploads (neeche uploadDir)
 */
@WebServlet("/DownloadCVServlet")
public class DownloadCVServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // LOGIN CHECK - bina login ke CV download nahi hogi
        HttpSession session = request.getSession(false);
        Integer sessionUserId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (sessionUserId == null || role == null) {
            response.sendRedirect("login.html");
            return;
        }

        int seekerId;
        try {
            seekerId = Integer.parseInt(request.getParameter("seekerId"));
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // PERMISSION CHANGE IDR SA: owner seeker ya employer hi download kar sakta hai
        boolean isOwner = "seeker".equalsIgnoreCase(role) && seekerId == sessionUserId;
        if (!isOwner && !"employer".equalsIgnoreCase(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String ownershipSql = "SELECT 1 FROM job_applications a JOIN jobs j ON a.job_id = j.id "
                            + "WHERE a.seeker_id = ? AND j.employer_id = ? LIMIT 1";
        String resumeSql = "SELECT resume_file_path FROM seeker_resume WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (!isOwner) {
                try (PreparedStatement ps = con.prepareStatement(ownershipSql)) {
                    ps.setInt(1, seekerId);
                    ps.setInt(2, sessionUserId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN);
                            return;
                        }
                    }
                }
            }

            String storedPath = null;
            try (PreparedStatement ps = con.prepareStatement(resumeSql)) {
                ps.setInt(1, seekerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        storedPath = rs.getString("resume_file_path");
                    }
                }
            }

            if (storedPath == null || storedPath.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String fileName = new File(storedPath).getName();
            // UPLOAD FOLDER CHANGE IDR SA (UploadCVServlet ke saath match hona chahiye)
            File uploadDir = new File(System.getProperty("user.home"), "smartcarrier_uploads");
            File file = new File(uploadDir, fileName);

            if (!file.exists() || !file.isFile()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String downloadName = fileName.replaceFirst("^\\d+_\\d+_", "");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + downloadName.replace("\"", "") + "\"");
            response.setContentLengthLong(file.length());

            try (FileInputStream in = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                out.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }
}
