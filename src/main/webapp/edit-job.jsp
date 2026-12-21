<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*, com.smartcareer.DBConnection" %>
<%--
   EDIT JOB PAGE (FR-02) - CHANGE GUIDE:
   - BACKGROUND / COLOUR / FONT: css/dashboard.css se (idr sa custom <style> bhi hai)
   - Form fields ke names UpdateJobServlet.java se match karte hain
   - Naya field add karna ho to yahan input + UpdateJobServlet SQL dono me dalein
--%>
<%!
    private static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    HttpSession sessionObj = request.getSession(false);
    Integer userId = (sessionObj != null) ? (Integer) sessionObj.getAttribute("userid") : null;
    String role = (sessionObj != null) ? (String) sessionObj.getAttribute("role") : null;

    // ROLE GUARD: sirf employer apni job edit kar sakta hai
    if (userId == null || role == null || !"employer".equalsIgnoreCase(role)) {
        response.sendRedirect("login.html");
        return;
    }

    int jobId = 0;
    try {
        jobId = Integer.parseInt(request.getParameter("id"));
    } catch (Exception e) {
        response.sendRedirect("employer-dashboard.jsp?error=missing");
        return;
    }

    String title = "";
    String company = "";
    String location = "";
    String salary = "";
    String description = "";
    String skillsRequired = "";
    boolean found = false;

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
             "SELECT title, company, location, salary, description, skills_required "
             + "FROM jobs WHERE id = ? AND employer_id = ?")) {
        ps.setInt(1, jobId);
        ps.setInt(2, userId);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                found = true;
                title = rs.getString("title") == null ? "" : rs.getString("title");
                company = rs.getString("company") == null ? "" : rs.getString("company");
                location = rs.getString("location") == null ? "" : rs.getString("location");
                salary = rs.getString("salary") == null ? "" : rs.getString("salary");
                description = rs.getString("description") == null ? "" : rs.getString("description");
                skillsRequired = rs.getString("skills_required") == null ? "" : rs.getString("skills_required");
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    if (!found) {
        response.sendRedirect("employer-dashboard.jsp?error=missing");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Job - SmartCareer</title>
    <link rel="icon" type="image/svg+xml" href="assets/favicon.svg">
    <link href="css/fonts.css" rel="stylesheet">
    <link href="css/dashboard.css" rel="stylesheet">
    <style>
        /* EDIT PAGE BACKGROUND - idr sa change hoga */
        body { background: #f5f2eb; }
        .edit-wrap { max-width: 760px; margin: 40px auto 60px; padding: 0 20px; }
        .edit-actions { display: flex; gap: 10px; align-items: center; }
        .btn-cancel {
            padding: 10px 18px; border-radius: 8px; text-decoration: none;
            background: #e2ded6; color: #2c2a24; font-weight: 600; font-size: 14px;
        }
        .btn-cancel:hover { background: #d6d0c4; }
    </style>
</head>
<body>

    <header>
        <a href="employer-dashboard.jsp" class="logo">SmartCareer</a>
        <nav class="nav">
            <a href="employer-dashboard.jsp">Dashboard</a>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </nav>
    </header>

    <div class="edit-wrap">
        <div class="page-head">
            <h1>Edit Job</h1>
            <p>Update your job listing details. Changes are saved to the database.</p>
        </div>

        <div class="card">
            <form action="UpdateJobServlet" method="POST">
                <input type="hidden" name="id" value="<%= jobId %>">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Job Title</label>
                        <input type="text" name="title" value="<%= esc(title) %>" required>
                    </div>
                    <div class="form-group">
                        <label>Company Name</label>
                        <input type="text" name="company" value="<%= esc(company) %>" required>
                    </div>
                    <div class="form-group">
                        <label>Location</label>
                        <input type="text" name="location" value="<%= esc(location) %>" required>
                    </div>
                    <div class="form-group">
                        <label>Salary Range</label>
                        <input type="text" name="salary" value="<%= esc(salary) %>" required>
                    </div>
                    <div class="form-group full">
                        <label>Required Skills</label>
                        <input type="text" name="skills_required" value="<%= esc(skillsRequired) %>" placeholder="e.g. Java, MySQL, Spring Boot">
                    </div>
                    <div class="form-group full">
                        <label>Job Description &amp; Requirements</label>
                        <textarea name="description" rows="5" required><%= esc(description) %></textarea>
                    </div>
                </div>
                <div class="edit-actions">
                    <button type="submit" class="btn-primary">Save Changes</button>
                    <a href="employer-dashboard.jsp" class="btn-cancel">Cancel</a>
                </div>
            </form>
        </div>
    </div>

    <footer class="site-footer">
        <strong>SmartCareer</strong> &bull; Edit Job &copy; 2026 &bull; Developed by Arham Imran
    </footer>

</body>
</html>
