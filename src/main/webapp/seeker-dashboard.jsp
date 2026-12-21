<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*, java.util.*, com.smartcareer.DBConnection, com.smartcareer.JobService, com.smartcareer.Candidate, com.smartcareer.CandidateView" %>
<%--
   SEEKER DASHBOARD - CHANGE GUIDE:
   - BACKGROUND / COLOUR / FONT: css/dashboard.css me (idr sa bhi custom <style> hai)
   - Yellow "Apply Now" button: neeche <style> .btn-yellow-apply
   - DB queries: neeche scriptlet me (profile, resume, stats, jobs, applications)
   - Status badges: badgeClass() function neeche
   - Messages/alerts: <% if (...) %> block neeche
   - CHANGE SUMMARY (dark theme -> light theme):
       * Apply button ka yellow rang teal kar diya (neeche <style>)
       * Admin guard / admin wording hata di gayi
       * NAYA: Withdraw application button + application status count cards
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
    // CHANGE: ADMIN DASHBOARD REMOVED - admin role ab allowed nahi, session clear kar ke login bhej dete hain.
    if ("admin".equalsIgnoreCase(role)) {
        response.sendRedirect("LogoutServlet");
        return;
    }
    // ROLE GUARD: sirf seeker hi seeker dashboard dekh sakta hai
    if (!"seeker".equalsIgnoreCase(role)) {
        response.sendRedirect("employer-dashboard.jsp");
        return;
    }

    String username = (String) sessionObj.getAttribute("username");
    if (username == null) username = "";

    String profileName = "";
    String profileSkills = "";
    String profileEducation = "";
    String profileExperience = "";

    String resumeName = "";
    String resumeEmail = username;
    String resumePhone = "";
    String resumeSummary = "";
    String resumeEducation = "";
    String resumeExperience = "";
    String resumeSkills = "";
    String cvPath = null;
    String cvFileName = "";
    String cvStatus = "";

    int openJobs = 0;
    int applicationCount = 0;

    List<Object[]> jobs = new ArrayList<Object[]>();
    List<Object[]> applications = new ArrayList<Object[]>();

    try (Connection con = DBConnection.getConnection()) {

        // PROFILE QUERY - idr sa change hoga (seekername/profile fields)
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT full_name, skills, education, experience FROM seeker_profile WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    profileName = rs.getString("full_name") == null ? "" : rs.getString("full_name");
                    profileSkills = rs.getString("skills") == null ? "" : rs.getString("skills");
                    profileEducation = rs.getString("education") == null ? "" : rs.getString("education");
                    profileExperience = rs.getString("experience") == null ? "" : rs.getString("experience");
                }
            }
        }

        // RESUME QUERY - idr sa change hoga (resume ke fields)
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT full_name, email, phone, summary, education, experience, skills, resume_file_path, cv_status "
                + "FROM seeker_resume WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    resumeName = rs.getString("full_name") == null ? "" : rs.getString("full_name");
                    resumeEmail = rs.getString("email") == null ? username : rs.getString("email");
                    resumePhone = rs.getString("phone") == null ? "" : rs.getString("phone");
                    resumeSummary = rs.getString("summary") == null ? "" : rs.getString("summary");
                    resumeEducation = rs.getString("education") == null ? "" : rs.getString("education");
                    resumeExperience = rs.getString("experience") == null ? "" : rs.getString("experience");
                    resumeSkills = rs.getString("skills") == null ? "" : rs.getString("skills");
                    cvPath = rs.getString("resume_file_path");
                    cvStatus = rs.getString("cv_status") == null ? "" : rs.getString("cv_status");
                }
            }
        }

        if (cvPath != null && !cvPath.trim().isEmpty()) {
            cvFileName = new java.io.File(cvPath).getName();
        }

        // OPEN JOBS COUNT - idr sa change hoga ('Active' status filter)
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM jobs WHERE status = 'Active'")) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) openJobs = rs.getInt(1);
            }
        }

        // MY APPLICATIONS QUERY - idr sa change hoga
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT a.id, a.status, DATE_FORMAT(a.applied_at, '%d %b %Y, %h:%i %p') AS applied_fmt, j.title, j.company, j.location "
                + "FROM job_applications a JOIN jobs j ON a.job_id = j.id "
                + "WHERE a.seeker_id = ? ORDER BY a.applied_at DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(new Object[] {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("company"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getString("applied_fmt")
                    });
                }
            }
        }
        applicationCount = applications.size();

        // JOBS QUERY (applied + reported status ke sath) - idr sa change hoga
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT j.id, j.title, j.company, j.location, j.salary, j.description, "
                + "DATE_FORMAT(j.created_at, '%d %b %Y') AS created_fmt, a.id AS app_id, "
                + "(SELECT COUNT(*) FROM job_reports r WHERE r.job_id = j.id AND r.reporter_id = ?) AS report_count, "
                + "j.skills_required "
                + "FROM jobs j LEFT JOIN job_applications a ON a.job_id = j.id AND a.seeker_id = ? "
                + "WHERE j.status = 'Active' ORDER BY j.created_at DESC")) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(new Object[] {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("company"),
                        rs.getString("location"),
                        rs.getString("salary"),
                        rs.getString("description"),
                        rs.getString("created_fmt"),
                        rs.getInt("app_id") != 0,
                        rs.getInt("report_count") > 0,
                        rs.getString("skills_required") == null ? "" : rs.getString("skills_required")
                    });
                }
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    String msg = request.getParameter("msg");

    // MVC VIEW: Candidate (Model) ko CandidateView se display karte hain
    Candidate welcomeCandidate = new Candidate(userId, profileName, username, profileSkills, profileEducation, profileExperience);
    String welcomeName = new CandidateView().displayCandidate(welcomeCandidate);

    // NEW FEATURE: APPLICATION STATUS COUNTS
    // Applications table me status ke hisab se ginti karte hain taake dashboard ke stat cards me dikhe.
    // Counts ka basis database ki job_applications table hi hai (koi extra query nahi).
    int pendingCount = 0;
    int shortlistedCount = 0;
    int rejectedCount = 0;
    for (Object[] app : applications) {
        String appStatus = (String) app[4];
        if ("Shortlisted".equalsIgnoreCase(appStatus)) shortlistedCount++;
        else if ("Rejected".equalsIgnoreCase(appStatus)) rejectedCount++;
        else pendingCount++;
    }

    // RECOMMENDATIONS (FR-07): profile/resume skills vs job skills - idr sa matching change hogi
    String matchSkills = profileSkills.trim().isEmpty() ? resumeSkills : profileSkills;
    List<JobService.Match> recommendedJobs = new JobService().recommendJobs(matchSkills, jobs, 3);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Seeker Dashboard - SmartCareer</title>
    <link rel="icon" type="image/svg+xml" href="assets/favicon.svg">
    <link href="css/fonts.css" rel="stylesheet">
    <link href="css/dashboard.css" rel="stylesheet">
    <style>
        /* CHANGE: pehle ye button YELLOW tha (dark theme ke liye). Light theme me ab teal hai.
           APPLY BUTTON COLOUR - apne hisab se background-color badal sakte hain. */
        .btn-yellow-apply {
            background-color: #0f766e;
            color: #ffffff;
            padding: 8px 18px;
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
            border-radius: 7px;
            display: inline-block;
            transition: background 0.18s ease;
            border: none;
            cursor: pointer;
        }
        .btn-yellow-apply:hover {
            background-color: #115e59;
            color: #ffffff;
            box-shadow: 0 4px 10px rgba(47, 107, 87, 0.25);
        }
    </style>
</head>
<body>

    <header>
        <!-- NAV LINKS CHANGE IDR SA: naya section add karna ho yahan link dalein -->
        <a href="seeker-dashboard.jsp" class="logo">SmartCareer</a>
        <nav class="nav">
            <a href="#jobs" class="active">Browse Jobs</a>
            <a href="#applications">My Applications</a>
            <a href="#profile">My Profile</a>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </nav>
    </header>

    <div class="container">
        <div class="page-head">
            <h1>Welcome, <%= esc(welcomeName) %></h1>
            <p>Job Seeker Dashboard &bull; Find jobs, apply, and keep your profile up to date.</p>
        </div>

        <%-- ALERT MESSAGES CHANGE IDR SA: har message ka text yahan --%>
        <% if ("applied".equals(msg)) { %>
            <div class="alert alert-success">Application submitted successfully.</div>
        <% } else if ("already".equals(msg)) { %>
            <div class="alert alert-info">You have already applied for this job.</div>
        <% } else if ("job_closed".equals(msg)) { %>
            <div class="alert alert-error">This job is no longer accepting applications.</div>
        <% } else if ("profile_saved".equals(msg)) { %>
            <div class="alert alert-success">Profile saved successfully.</div>
        <% } else if ("resume_saved".equals(msg)) { %>
            <div class="alert alert-success">Resume saved successfully.</div>
        <% } else if ("cv_uploaded".equals(msg)) { %>
            <div class="alert alert-success">CV uploaded successfully.</div>
        <% } else if ("cv_error".equals(msg)) { %>
            <div class="alert alert-error">CV upload failed. Please use a PDF, DOC or DOCX file (max 10 MB).</div>
        <% } else if ("withdrawn".equals(msg)) { %>
            <div class="alert alert-success">Application withdrawn successfully.</div>
        <% } else if ("withdraw_locked".equals(msg)) { %>
            <div class="alert alert-error">This application can no longer be withdrawn because the status has changed.</div>
        <% } else if ("withdraw_error".equals(msg)) { %>
            <div class="alert alert-error">Could not withdraw the application. Please try again.</div>
        <% } else if ("reported".equals(msg)) { %>
            <div class="alert alert-success">Job reported successfully. Our team will review it.</div>
        <% } else if ("report_exists".equals(msg)) { %>
            <div class="alert alert-info">You have already reported this job. Review is pending.</div>
        <% } else if ("report_reason".equals(msg)) { %>
            <div class="alert alert-error">Please write a reason between 5 and 200 characters.</div>
        <% } else if ("report_job_closed".equals(msg)) { %>
            <div class="alert alert-error">This job is no longer active, so it cannot be reported.</div>
        <% } else if ("report_error".equals(msg)) { %>
            <div class="alert alert-error">Could not submit the report. Please try again.</div>
        <% } else if ("error".equals(msg)) { %>
            <div class="alert alert-error">Something went wrong. Please try again.</div>
        <% } %>

        <%-- STATS CARDS CHANGE IDR SA:
             CHANGE: pehle 3 cards the (Open Jobs / Applications Sent / Profile Status).
             Ab 4 cards hain aur naye 2 cards DB se aane wale application counts dikhate hain. --%>
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-title">Open Jobs</div>
                <div class="stat-value"><%= openJobs %></div>
                <div class="stat-foot">Active listings</div>
            </div>
            <div class="stat-card green">
                <div class="stat-title">Applications Sent</div>
                <div class="stat-value"><%= applicationCount %></div>
                <div class="stat-foot">Total applications</div>
            </div>
            <div class="stat-card amber">
                <div class="stat-title">Shortlisted</div>
                <div class="stat-value"><%= shortlistedCount %></div>
                <div class="stat-foot">Selected for review</div>
            </div>
            <div class="stat-card pink">
                <div class="stat-title">Pending / Rejected</div>
                <div class="stat-value"><%= pendingCount %> / <%= rejectedCount %></div>
                <div class="stat-foot">Profile: <%= profileName.isEmpty() ? "Incomplete" : "Complete" %></div>
            </div>
        </div>

        <%-- RECOMMENDED JOBS (FR-07): skills vs job requirements match % ke sath - idr sa change hogi --%>
        <div class="card" id="recommended">
            <h2>Recommended for You <span class="sub"><%= recommendedJobs.size() %> match(es)</span></h2>
            <% if (recommendedJobs.isEmpty()) { %>
                <div class="empty">Add skills to your profile (or resume) to get job recommendations.</div>
            <% } else { %>
                <div class="jobs-grid">
                    <% for (JobService.Match match : recommendedJobs) {
                            Object[] job = match.getJob();
                            boolean applied = (Boolean) job[7];
                    %>
                        <div class="job-item">
                            <h3><%= esc((String) job[1]) %></h3>
                            <div class="company"><%= esc((String) job[2]) %></div>
                            <div class="meta"><strong>Match:</strong> <%= match.getScore() %>%</div>
                            <div class="meta"><strong>Skills:</strong> <%= esc((String) job[9]) %></div>
                            <div class="foot">
                                <% if (applied) { %>
                                    <span class="badge badge-applied">Applied</span>
                                <% } else { %>
                                    <a href="ApplyJobServlet?jobId=<%= job[0] %>" class="btn-yellow-apply">Apply Now</a>
                                <% } %>
                            </div>
                        </div>
                    <% } %>
                </div>
            <% } %>
        </div>

        <div class="two-col">
            <div class="card" id="profile">
                <h2>My Profile</h2>
                <%-- PROFILE FORM: fields change karne ho to ProfileServlet bhi update karein --%>
                <form action="ProfileServlet" method="POST">
                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text" name="full_name" value="<%= esc(profileName) %>" placeholder="Your full name" required>
                    </div>
                    <div class="form-group">
                        <label>Skills</label>
                        <textarea name="skills" placeholder="Java, MySQL, HTML, CSS..."><%= esc(profileSkills) %></textarea>
                    </div>
                    <div class="form-group">
                        <label>Education</label>
                        <textarea name="education" placeholder="BS Software Engineering, XYZ University"><%= esc(profileEducation) %></textarea>
                    </div>
                    <div class="form-group">
                        <label>Experience</label>
                        <textarea name="experience" placeholder="Internships, projects, work experience"><%= esc(profileExperience) %></textarea>
                    </div>
                    <button type="submit" class="btn-primary">Save Profile</button>
                </form>
            </div>

            <div class="card">
                <h2>Upload CV</h2>
                <% if (!cvFileName.isEmpty()) { %>
                    <div class="alert alert-info" style="margin-bottom: 16px;">
                        Current CV: <a href="DownloadCVServlet?seekerId=<%= userId %>" target="_blank"><%= esc(cvFileName.replaceFirst("^\\d+_\\d+_", "")) %></a>
                        <%-- CV VERIFICATION BADGE (FR-06): status database se aata hai --%>
                        <% if ("Verified".equalsIgnoreCase(cvStatus)) { %>
                            <span class="badge badge-active" style="margin-left: 8px;">CV Verified</span>
                        <% } else if ("Rejected".equalsIgnoreCase(cvStatus)) { %>
                            <span class="badge badge-rejected" style="margin-left: 8px;">CV Rejected</span>
                        <% } %>
                    </div>
                <% } %>
                <form action="UploadCVServlet" method="POST" enctype="multipart/form-data">
                    <div class="form-group">
                        <label>Select CV File (PDF / DOC / DOCX)</label>
                        <input type="file" name="cvFile" accept=".pdf,.doc,.docx" required>
                    </div>
                    <button type="submit" class="btn-primary">Upload CV</button>
                    <div class="hint">Maximum file size: 10 MB. Employers can download this CV from their dashboard.</div>
                </form>
            </div>
        </div>

        <div class="card">
            <h2>Resume Builder <span class="sub">Saved to database</span></h2>
            <form action="SaveResumeServlet" method="POST">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Full Name</label>
                        <input type="text" name="fullName" value="<%= esc(resumeName) %>" placeholder="Your full name" required>
                    </div>
                    <div class="form-group">
                        <label>Email</label>
                        <input type="email" name="email" value="<%= esc(resumeEmail) %>" placeholder="you@example.com">
                    </div>
                    <div class="form-group">
                        <label>Phone</label>
                        <input type="text" name="phone" value="<%= esc(resumePhone) %>" placeholder="03001234567">
                    </div>
                    <div class="form-group">
                        <label>Skills</label>
                        <input type="text" name="skills" value="<%= esc(resumeSkills) %>" placeholder="Java, MySQL, Spring Boot">
                    </div>
                    <div class="form-group full">
                        <label>Professional Summary</label>
                        <textarea name="summary" placeholder="Short introduction about yourself"><%= esc(resumeSummary) %></textarea>
                    </div>
                    <div class="form-group">
                        <label>Education</label>
                        <textarea name="education" placeholder="Degrees and certifications"><%= esc(resumeEducation) %></textarea>
                    </div>
                    <div class="form-group">
                        <label>Experience</label>
                        <textarea name="experience" placeholder="Work or internship experience"><%= esc(resumeExperience) %></textarea>
                    </div>
                </div>
                <button type="submit" class="btn-primary">Save Resume</button>
            </form>
        </div>

        <div class="card" id="jobs">
            <h2>Browse Jobs <span class="sub"><%= jobs.size() %> active listing(s)</span></h2>
            <%-- JOB CARDS: id="jobs" yahan se start; Apply/Report buttons neeche --%>
            <% if (!jobs.isEmpty()) { %>
                <div class="filter-bar">
                    <input type="text" id="jobFilter" placeholder="Search by job title, company or location..." autocomplete="off" oninput="filterJobs()">
                </div>
            <% } %>
            <% if (jobs.isEmpty()) { %>
                <div class="empty">No active jobs available right now. Please check back later.</div>
            <% } else { %>
                <div class="jobs-grid" id="jobsGrid">
                    <% for (Object[] job : jobs) {
                            boolean applied = (Boolean) job[7];
                            boolean reported = (Boolean) job[8];
                            String requiredSkills = (String) job[9];
                    %>
                        <div class="job-item">
                            <h3><%= esc((String) job[1]) %></h3>
                            <div class="company"><%= esc((String) job[2]) %></div>
                            <div class="meta">Location: <%= esc((String) job[3]) %></div>
                            <div class="meta">Posted: <%= esc((String) job[6]) %></div>
                            <div class="desc"><%= esc((String) job[5]) %></div>
                            <% if (requiredSkills != null && !requiredSkills.trim().isEmpty()) { %>
                                <div class="meta"><strong>Skills:</strong> <%= esc(requiredSkills) %></div>
                            <% } %>
                            <div class="foot">
                                <span class="salary"><%= esc((String) job[4]) %></span>
                                <% if (applied) { %>
                                    <span class="badge badge-applied">Applied</span>
                                <% } else { %>
                                    <a href="ApplyJobServlet?jobId=<%= job[0] %>" class="btn-yellow-apply">Apply Now</a>
                                <% } %>
                            </div>
                            <% if (reported) { %>
                                <%-- CHANGE: "Reported to Admin" text hata diya kyunki admin dashboard remove ho gaya --%>
                                <span class="badge badge-pending" style="margin-top: 10px;">Reported</span>
                            <% } else { %>
                                <details class="report-box">
                                    <summary>Report Job</summary>
                                    <form action="ReportJobServlet" method="post">
                                        <input type="hidden" name="jobId" value="<%= job[0] %>">
                                        <input type="text" name="reason" minlength="5" maxlength="200"
                                               placeholder="Why report this job? (5-200 characters)" required>
                                        <button type="submit">Submit Report</button>
                                    </form>
                                </details>
                            <% } %>
                        </div>
                    <% } %>
                </div>
            <% } %>
        </div>

        <div class="card" id="applications">
            <h2>My Applications <span class="sub"><%= applicationCount %> total</span></h2>
            <%-- CHANGE (NEW FEATURE): Action column add hui hai. Pending application ko
                 WithdrawApplicationServlet se withdraw kar sakte hain (DB se delete hoti hai). --%>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Job</th>
                            <th>Company</th>
                            <th>Location</th>
                            <th>Status</th>
                            <th>Applied On</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (applications.isEmpty()) { %>
                            <tr><td colspan="6" class="empty">You have not applied for any job yet.</td></tr>
                        <% } else {
                                for (Object[] app : applications) {
                                    boolean canWithdraw = "Pending".equalsIgnoreCase((String) app[4]);
                        %>
                            <tr>
                                <td><strong><%= esc((String) app[1]) %></strong></td>
                                <td><%= esc((String) app[2]) %></td>
                                <td><%= esc((String) app[3]) %></td>
                                <td><span class="badge <%= badgeClass((String) app[4]) %>"><%= esc((String) app[4]) %></span></td>
                                <td><%= esc((String) app[5]) %></td>
                                <td>
                                    <% if (canWithdraw) { %>
                                        <a href="WithdrawApplicationServlet?id=<%= app[0] %>" class="btn-action btn-delete"
                                           onclick="return confirm('Withdraw this application? It will be removed from the database.');">Withdraw</a>
                                    <% } else { %>
                                        <span style="color: #8a8479; font-size: 12px;">Locked</span>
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
        <strong>SmartCareer</strong> &bull; Job Seeker Dashboard &copy; 2026 &bull; Developed by Arham Imran
    </footer>

    <script>
        // JOB FILTER (live search) - idr sa change hoga
        function filterJobs() {
            var q = document.getElementById('jobFilter').value.trim().toLowerCase();
            var grid = document.getElementById('jobsGrid');
            if (!grid) return;
            var items = grid.querySelectorAll('.job-item');
            var visible = 0;
            items.forEach(function (item) {
                var hit = !q || item.textContent.toLowerCase().indexOf(q) !== -1;
                item.style.display = hit ? '' : 'none';
                if (hit) visible++;
            });
            var note = document.getElementById('filterEmpty');
            if (!note) {
                note = document.createElement('div');
                note.id = 'filterEmpty';
                note.className = 'empty';
                note.style.gridColumn = '1 / -1';
                note.textContent = 'No jobs match your search.';
                grid.appendChild(note);
            }
            note.style.display = visible === 0 ? '' : 'none';
        }
    </script>

</body>
</html>