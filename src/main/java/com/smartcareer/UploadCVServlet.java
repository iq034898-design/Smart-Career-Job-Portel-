package com.smartcareer;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

/*
 * CV UPLOAD + VERIFICATION - idr sa change hoga:
 *  - FILE SIZE / TYPES / VERIFICATION: CVService.java me
 *  - UPLOAD FOLDER: user.home/smartcarrier_uploads (neeche uploadPath)
 *  - CV status database me save hota hai (Verified / Rejected)
 */
@WebServlet("/UploadCVServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2,
                 // MAX FILE SIZE CHANGE IDR SA (abhi 10 MB, CVService.MAX_CV_SIZE bhi same rakhein)
                 maxFileSize = 1024 * 1024 * 10,
                 // MAX REQUEST SIZE CHANGE IDR SA (abhi 50 MB)
                 maxRequestSize = 1024 * 1024 * 50)
public class UploadCVServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ROLE CHECK - sirf seeker CV upload kar sakta hai
        HttpSession session = request.getSession(false);
        Integer userId = (session != null) ? (Integer) session.getAttribute("userid") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (userId == null || role == null || !"seeker".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }

        Part filePart = request.getPart("cvFile");
        String submitted = (filePart != null) ? filePart.getSubmittedFileName() : null;

        if (submitted == null || submitted.trim().isEmpty()) {
            response.sendRedirect("seeker-dashboard.jsp?msg=cv_error");
            return;
        }

        // CV VERIFICATION: file type, size aur signature check (logic CVService me hai)
        CVService cvService = new CVService();
        String verification;
        try {
            verification = cvService.verifyCV(filePart);
        } catch (IOException e) {
            verification = CVService.REJECTED;
        }
        if (!CVService.VERIFIED.equals(verification)) {
            response.sendRedirect("seeker-dashboard.jsp?msg=cv_error");
            return;
        }

        String original = new File(submitted).getName();

        // UPLOAD FOLDER CHANGE IDR SA (abhi user home ke andar smartcarrier_uploads)
        String uploadPath = System.getProperty("user.home") + File.separator + "smartcarrier_uploads";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String storedName = userId + "_" + System.currentTimeMillis() + "_" + original.replaceAll("[^A-Za-z0-9._-]", "_");
        filePart.write(uploadPath + File.separator + storedName);
        String filePath = storedName;

        // CV STATUS DB ME SAVE - idr sa change hoga
        String query = "INSERT INTO seeker_resume (user_id, resume_file_path, cv_status) VALUES (?, ?, ?) "
                     + "ON DUPLICATE KEY UPDATE resume_file_path = ?, cv_status = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            ps.setString(2, filePath);
            ps.setString(3, verification);
            ps.setString(4, filePath);
            ps.setString(5, verification);
            ps.executeUpdate();

            PortalLogger.getInstance().log("CV uploaded and " + verification + " for candidate #" + userId);
            response.sendRedirect("seeker-dashboard.jsp?msg=cv_uploaded");

        } catch (Exception e) {
            PortalLogger.getInstance().log("CV upload failed", e);
            response.sendRedirect("seeker-dashboard.jsp?msg=cv_error");
        }
    }
}
