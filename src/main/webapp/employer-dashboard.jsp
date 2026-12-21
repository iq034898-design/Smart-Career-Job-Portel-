<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*, java.util.*, com.smartcareer.DBConnection" %>
<%--
   EMPLOYER DASHBOARD - CHANGE GUIDE:
   - BACKGROUND / COLOUR / FONT: css/dashboard.css
   - Stats cards, forms aur tables ka colour dashboard.css se change hota hai
   - DB queries neeche scriptlet me (company profile, counts, applicants, jobs)
   - Messages/alerts neeche <% if (...msg...) %> block me
   - Shortlist / Reject / Reset statuses: js ka koi kaam nahi, servlet links hain neeche
   - CHANGE SUMMARY (is exam version me):
       * Admin dashboard remove, admin wording hata di
       * NAYA: Jobs table me "Applicants" column (DB count) + Close/Reopen button
       * NAYA: "Pending Review" stat card
       * Theme dark se light professional ho gaya (css/dashboard.css)
--%>
<%!
    private static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // STATUS BADGE COLOUR CLASS - idr sa change hoga
    private static String badgeClass(String status) {
        if (status == null) return "badge-pending";
        String s = status.trim().toLowerCase();
        if (s.equals("shortlisted")) return "badge-shortlisted";
        if (s.equals("rejected")) return "badge-rejected";
        if (s.equals("active")) return "badge-active";
        // CHANGE (NEW FEATURE): Close/Reopen ke liye 'Closed' badge ka rang
        if (s.equals("closed")) return "badge-closed";
        return "badge-pending";
    }
%>
<%
    HttpSession sessionObj = request.getSession(false);
    Integer userId = (sessionObj != null) ? (Integer) sessionObj.getAttribute("userid") : null;
    String role = (sessionObj != null) ? (String) sessionObj.getAttribute("role") : null;

    if (userId == null || role == null) {
        response.sendRedirect("login.html");
        return;
    }
    // CHANGE: ADMIN DASHBOARD REMOVED - admin role allowed nahi, session clear kar ke login bhejte hain.
    if ("admin".equalsIgnoreCase(role)) {
        response.sendRedirect("LogoutServlet");
        return;
    }
    // ROLE GUARD: sirf employer hi employer dashboard dekh sakta hai
    if (!"employer".equalsIgnoreCase(role)) {
        response.sendRedirect("seeker-dashboard.jsp");
        return;
    }

    String username = (String) sessionObj.getAttribute("username");
    if (username == null) username = "";

    String companyName = "";
    String industry = "";
    String phone = "";

    int totalJobs = 0;
    int activeJobs = 0;
    int totalApplications = 0;

    List<Object[]> jobs = new ArrayList<Object[]>();
    List<Object[]> applications = new ArrayList<Object[]>();

    try (Connection con = DBConnection.getConnection()) {

        // COMPANY PROFILE QUERY - idr sa change hoga
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT company_name, industry, phone FROM employer_profile WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    companyName = rs.getString("company_name") == null ? "" : rs.getString("company_name");
                    industry = rs.getString("industry") == null ? "" : rs.getString("industry");
                    phone = rs.getString("phone") == null ? "" : rs.getString("phone");
                }
            }
        }

        // STATS COUNTS QUERY - idr sa change hoga (Total / Active jobs)
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*), SUM(CASE WHEN status = 'Active' THEN 1 ELSE 0 END) FROM jobs WHERE employer_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalJobs = rs.getInt(1);
                    activeJobs = rs.getInt(2);
                }
            }
        }

        // APPLICANTS QUERY - idr sa change hoga (name/email/phone/CV fields)
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT a.id, a.status, DATE_FORMAT(a.applied_at, '%d %b %Y, %h:%i %p') AS applied_fmt, j.title, "
                + "COALESCE(sr.full_name, sp.full_name, u.username) AS applicant_name, "
                + "COALESCE(sr.email, u.username) AS applicant_email, "
                + "sr.phone AS applicant_phone, u.id AS seeker_id, "
                + "CASE WHEN sr.resume_file_path IS NULL OR sr.resume_file_path = '' THEN 0 ELSE 1 END AS has_cv, "
                + "sr.cv_status AS cv_status "
                + "FROM job_applications a "
                + "JOIN jobs j ON a.job_id = j.id "
                + "JOIN user u ON a.seeker_id = u.id "
                + "LEFT JOIN seeker_resume sr ON sr.user_id = u.id "
                + "LEFT JOIN seeker_profile sp ON sp.user_id = u.id "
                + "WHERE j.employer_id = ? ORDER BY a.applied_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(new Object[] {
                        rs.getInt("id"),
                        rs.getString("applicant_name"),
                        rs.getString("applicant_email"),
                        rs.getString("applicant_phone") == null ? "" : rs.getString("applicant_phone"),
                        rs.getString("title"),
                        rs.getString("status"),
                        rs.getString("applied_fmt"),
                        rs.getInt("seeker_id"),
                        rs.getInt("has_cv") == 1,
                        rs.getString("cv_status") == null ? "" : rs.getString("cv_status")
                    });
                }
            }
        }
        totalApplications = applications.size();

        // MY POSTED JOBS QUERY - idr sa change hoga
        // CHANGE (NEW FEATURE): har job ke sath us job par aane wali applications ki count
        // bhi database se nikal rahe hain (subquery job_applications par).
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT j.id, j.title, j.company, j.location, j.salary, j.status, "
                + "DATE_FORMAT(j.created_at, '%d %b %Y') AS created_fmt, j.skills_required, "
                + "(SELECT COUNT(*) FROM job_applications a WHERE a.job_id = j.id) AS app_count "
                + "FROM jobs j WHERE j.employer_id = ? ORDER BY j.created_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(new Object[] {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("company"),
                        rs.getString("location"),
                        rs.getString("salary"),
                        rs.getString("status"),
                        rs.getString("created_fmt"),
                        rs.getString("skills_required") == null ? "" : rs.getString("skills_required"),
                        rs.getInt("app_count")
                    });
                }
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    String msg = request.getParameter("msg");
    String error = request.getParameter("error");

    int shortlistedCount = 0;
    // CHANGE (NEW FEATURE): Pending applications ki ginti (naya stat card)
    int pendingCount = 0;
    for (Object[] app : applications) {
        if ("Shortlisted".equalsIgnoreCase((String) app[5])) shortlistedCount++;
        else if ("Pending".equalsIgnoreCase((String) app[5])) pendingCount++;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Employer Dashboard - SmartCareer</title>
    <link rel="icon" type="image/svg+xml" href="assets/favicon.svg">
    <link href="css/fonts.css" rel="stylesheet">
    <link href="css/dashboard.css" rel="stylesheet">
</head>
<body>

    <header>
        <!-- NAV LINKS CHANGE IDR SA: naya section add karna ho yahan link dalein -->
        <a href="employer-dashboard.jsp" class="logo">SmartCareer</a>
        <nav class="nav">
            <a href="#profile">Company Profile</a>
            <a href="#post-job">Post Job</a>
            <a href="#applicants" class="active">Applicants</a>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </nav>
    </header>

    <div class="container">
        <div class="page-head">
            <h1>Employer Dashboard</h1>
            <p><%= esc(companyName.isEmpty() ? username : companyName) %> &bull; Manage your company profile, jobs and applicants.</p>
        </div>

        <%-- ALERT MESSAGES CHANGE IDR SA: har message ka text yahan --%>
        <% if ("job_posted".equals(msg)) { %>
            <div class="alert alert-success">Job posted successfully.</div>
        <% } else if ("job_updated".equals(msg)) { %>
            <div class="alert alert-success">Job updated successfully.</div>
        <% } else if ("deleted".equals(msg)) { %>
            <div class="alert alert-success">Job listing deleted successfully.</div>
        <% } else if ("profile_saved".equals(msg)) { %>
            <div class="alert alert-success">Company profile saved successfully.</div>
        <% } else if ("status".equals(msg)) { %>
            <div class="alert alert-success">Applicant status updated.</div>
        <% } else if ("closed".equals(msg)) { %>
            <div class="alert alert-success">Job closed. It is no longer visible to job seekers.</div>
        <% } else if ("reopened".equals(msg)) { %>
            <div class="alert alert-success">Job reopened and is live again.</div>
        <% } else if ("toggle_error".equals(msg)) { %>
            <div class="alert alert-error">Could not change the job status. Please try again.</div>
        <% } else if ("missing".equals(error)) { %>
            <div class="alert alert-error">Please fill all required fields.</div>
        <% } else if (error != null) { %>
            <div class="alert alert-error">Something went wrong. Please try again.</div>
        <% } %>

        <%-- STATS CARDS CHANGE IDR SA (total jobs / active / applications / shortlisted)
             CHANGE (NEW FEATURE): 5th card "Pending Review" add hua hai jo DB se count leta hai. --%>
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-title">Total Jobs Posted</div>
                <div class="stat-value"><%= totalJobs %></div>
            </div>
            <div class="stat-card green">
                <div class="stat-title">Active Job Listings</div>
                <div class="stat-value"><%= activeJobs %></div>
            </div>
            <div class="stat-card amber">
                <div class="stat-title">Applications Received</div>
                <div class="stat-value"><%= totalApplications %></div>
            </div>
            <div class="stat-card pink">
                <div class="stat-title">Shortlisted</div>
                <div class="stat-value"><%= shortlistedCount %></div>
            </div>
            <div class="stat-card amber">
                <div class="stat-title">Pending Review</div>
                <div class="stat-value"><%= pendingCount %></div>
            </div>
        </div>

        <div class="card" id="profile">
            <h2>Company Profile</h2>
            <%-- COMPANY PROFILE FORM: field names EmployerProfileServlet se match karte hain --%>
            <form action="EmployerProfileServlet" method="POST">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Company Name</label>
                        <input type="text" name="company_name" value="<%= esc(companyName) %>" placeholder="e.g. Skylabs AI" required>
                    </div>
                    <div class="form-group">
                        <label>Industry</label>
                        <input type="text" name="industry" value="<%= esc(industry) %>" placeholder="e.g. Software / IT">
                    </div>
                    <div class="form-group">
                        <label>Contact Phone</label>
                        <input type="text" name="phone" value="<%= esc(phone) %>" placeholder="03001234567">
                    </div>
                    <div class="form-group">
                        <label>Account Email</label>
                        <input type="text" value="<%= esc(username) %>" disabled>
                    </div>
                </div>
                <button type="submit" class="btn-primary">Save Company Profile</button>
            </form>
        </div>

        <div class="card" id="post-job">
            <h2>Post a New Job</h2>
            <%-- POST JOB FORM: naya field dalna ho to PostJobServlet.java bhi update karein --%>
            <form action="PostJobServlet" method="POST">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Job Title</label>
                        <input type="text" name="title" placeholder="e.g. Senior Java Developer" required>
                    </div>
                    <div class="form-group">
                        <label>Company Name</label>
                        <input type="text" name="company" value="<%= esc(companyName) %>" placeholder="e.g. Skylabs AI" required>
                    </div>
                    <div class="form-group">
                        <label>Location</label>
                        <input type="text" name="location" placeholder="e.g. Islamabad / Remote" required>
                    </div>
                    <div class="form-group">
                        <label>Salary Range</label>
                        <input type="text" name="salary" placeholder="e.g. 150,000 - 200,000 PKR" required>
                    </div>
                    <div class="form-group">
                        <%-- REQUIRED SKILLS (FR-07): recommendation matching isi field se hoti hai --%>
                        <label>Required Skills</label>
                        <input type="text" name="skills_required" placeholder="e.g. Java, MySQL, Spring Boot">
                    </div>
                    <div class="form-group full">
                        <label>Job Description &amp; Requirements</label>
                        <textarea name="description" rows="4" placeholder="Mention job roles, skills required, experience, etc." required></textarea>
                    </div>
                </div>
                <button type="submit" class="btn-primary">Publish Job</button>
            </form>
        </div>

        <div class="card">
            <h2>My Posted Jobs <span class="sub"><%= jobs.size() %> total</span></h2>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Title</th>
                            <th>Location</th>
                            <th>Salary</th>
                            <th>Status</th>
                            <%-- CHANGE (NEW FEATURE): Applicants column --%>
                            <th>Applicants</th>
                            <th>Posted On</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (jobs.isEmpty()) { %>
                            <tr><td colspan="7" class="empty">No jobs posted yet. Use the form above to post your first job.</td></tr>
                        <% } else {
                               for (Object[] job : jobs) {
                                   boolean isActive = "Active".equalsIgnoreCase((String) job[5]);
                        %>
                            <tr>
                                <td><strong><%= esc((String) job[1]) %></strong><br><small><%= esc((String) job[2]) %></small>
                                    <% if (!((String) job[7]).trim().isEmpty()) { %>
                                        <br><small style="color: #6b655b;">Skills: <%= esc((String) job[7]) %></small>
                                    <% } %>
                                </td>
                                <td><%= esc((String) job[3]) %></td>
                                <td><%= esc((String) job[4]) %></td>
                                <td><span class="badge <%= badgeClass((String) job[5]) %>"><%= esc((String) job[5]) %></span></td>
                                <td><strong><%= job[8] %></strong></td>
                                <td><%= esc((String) job[6]) %></td>
                                <td>
                                    <%-- EDIT JOB (FR-02): edit-job.jsp pre-filled form kholta hai --%>
                                    <a href="edit-job.jsp?id=<%= job[0] %>" class="btn-action btn-view">Edit</a>
                                    <%-- CHANGE (NEW FEATURE): Close / Reopen job listing
                                         ToggleJobStatusServlet database me jobs.status Active <-> Closed karta hai. --%>
                                    <% if (isActive) { %>
                                        <a href="ToggleJobStatusServlet?id=<%= job[0] %>" class="btn-action btn-warn"
                                           onclick="return confirm('Close this job? Seekers will not be able to apply anymore.');">Close</a>
                                    <% } else { %>
                                        <a href="ToggleJobStatusServlet?id=<%= job[0] %>" class="btn-action btn-ok">Reopen</a>
                                    <% } %>
                                    <a href="DeleteJobServlet?id=<%= job[0] %>" class="btn-action btn-delete"
                                       onclick="return confirm('Are you sure you want to delete this job? All its applications will also be removed.');">Delete</a>
                                </td>
                            </tr>
                        <%     }
                           } %>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card" id="applicants">
            <h2>Job Applications Received <span class="sub"><%= totalApplications %> applicant(s)</span></h2>
            <%-- APPLICANT ACTIONS CHANGE IDR SA: Shortlist / Reject / Reset statuses --%>
            <% if (!applications.isEmpty()) { %>
                <div class="filter-bar">
                    <input type="text" id="applicantFilter" placeholder="Search applicant name, email, job title or status..." autocomplete="off" oninput="filterApplicants()">
                </div>
            <% } %>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Applicant</th>
                            <th>Applied Job</th>
                            <th>CV</th>
                            <th>Status</th>
                            <th>Applied On</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody id="applicantsBody">
                        <% if (applications.isEmpty()) { %>
                            <tr><td colspan="6" class="empty">No applications received yet.</td></tr>
                        <% } else {
                               for (Object[] app : applications) {
                                   int appId = (Integer) app[0];
                                   String status = (String) app[5];
                        %>
                            <tr>
                                <td>
                                    <strong><%= esc((String) app[1]) %></strong><br>
                                    <small><a href="mailto:<%= esc((String) app[2]) %>"><%= esc((String) app[2]) %></a>
                                    <%= ((String) app[3]).isEmpty() ? "" : "&bull; " + esc((String) app[3]) %></small>
                                </td>
                                <td><%= esc((String) app[4]) %></td>
                                <td>
                                    <% if ((Boolean) app[8]) { %>
                                        <a href="DownloadCVServlet?seekerId=<%= app[7] %>" class="btn-action btn-view">Download CV</a>
                                        <%-- CV VERIFICATION STATUS (FR-06) --%>
                                        <% if ("Verified".equalsIgnoreCase((String) app[9])) { %>
                                            <br><span class="badge badge-active" style="margin-top: 6px;">CV Verified</span>
                                        <% } else if ("Rejected".equalsIgnoreCase((String) app[9])) { %>
                                            <br><span class="badge badge-rejected" style="margin-top: 6px;">CV Rejected</span>
                                        <% } %>
                                    <% } else { %>
                                        <span style="color: #6b655b; font-size: 12px;">No CV</span>
                                    <% } %>
                                </td>
                                <td><span class="badge <%= badgeClass(status) %>"><%= esc(status) %></span></td>
                                <td><%= esc((String) app[6]) %></td>
                                <td>
                                    <% if (!"Shortlisted".equalsIgnoreCase(status)) { %>
                                        <a href="UpdateApplicationServlet?id=<%= appId %>&status=Shortlisted" class="btn-action btn-ok">Shortlist</a>
                                    <% } %>
                                    <% if (!"Rejected".equalsIgnoreCase(status)) { %>
                                        <a href="UpdateApplicationServlet?id=<%= appId %>&status=Rejected" class="btn-action btn-delete">Reject</a>
                                    <% } %>
                                    <% if (!"Pending".equalsIgnoreCase(status)) { %>
                                        <a href="UpdateApplicationServlet?id=<%= appId %>&status=Pending" class="btn-action btn-warn">Reset</a>
                                    <% } %>
                                </td>
                            </tr>
                        <%     }
                           } %>
                    </tbody>
                </table>
            </div>
        </div>

    </div>

    <footer class="site-footer">
        <strong>SmartCareer</strong> &bull; Employer Dashboard &copy; 2026 &bull; Developed by Arham Imran
    </footer>

    <script>
        // APPLICANT TABLE LIVE SEARCH - idr sa change hoga
        function filterApplicants() {
            var q = document.getElementById('applicantFilter').value.trim().toLowerCase();
            var body = document.getElementById('applicantsBody');
            if (!body) return;
            var rows = body.querySelectorAll('tr:not(.filter-empty)');
            var visible = 0;
            rows.forEach(function (row) {
                if (!row.querySelector('td:not([colspan])')) return;
                var hit = !q || row.textContent.toLowerCase().indexOf(q) !== -1;
                row.style.display = hit ? '' : 'none';
                if (hit) visible++;
            });
            var note = body.querySelector('.filter-empty');
            if (!note) {
                note = document.createElement('tr');
                note.className = 'filter-empty';
                note.innerHTML = '<td colspan="6" class="empty">No applicants match your search.</td>';
                body.appendChild(note);
            }
            note.style.display = visible === 0 ? '' : 'none';
        }
    </script>

</body>
</html>
