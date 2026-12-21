<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
   UPLOAD CV PAGE - CHANGE GUIDE:
   - BACKGROUND / COLOUR / FONT: css/dashboard.css
   - Allowed formats / max size text: neeche page-head paragraph
   - Upload logic: UploadCVServlet.java (file types + size wahan se change hote hain)
--%>
<%
    HttpSession sessionObj = request.getSession();
    Object obj = sessionObj.getAttribute("userid");
    if (obj == null) {
        response.sendRedirect("login.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Upload CV - Smart Career</title>
<link rel="icon" type="image/svg+xml" href="assets/favicon.svg">
<link href="css/fonts.css" rel="stylesheet">
<link href="css/dashboard.css" rel="stylesheet">
</head>
<body>

    <header>
        <a href="index.html" class="logo">SmartCareer</a>
        <nav class="nav">
            <a href="seeker-dashboard.jsp">Dashboard</a>
            <a href="LogoutServlet" class="btn-logout">Logout</a>
        </nav>
    </header>

    <div class="container" style="max-width: 620px;">
        <div class="page-head">
            <!-- FORMAT / SIZE TEXT CHANGE IDR SA (asli limit UploadCVServlet.java me hai) -->
            <h1>Upload Your CV</h1>
            <p>Accepted formats: PDF, DOC, DOCX &bull; Maximum size 10 MB</p>
        </div>

        <div class="card">
            <% if ("success".equals(request.getParameter("status")) || "cv_uploaded".equals(request.getParameter("msg"))) { %>
                <div class="alert alert-success">CV uploaded successfully.</div>
            <% } else if (request.getParameter("msg") != null) { %>
                <div class="alert alert-error">Upload failed. Please choose a PDF, DOC or DOCX file (max 10 MB).</div>
            <% } %>

            <form action="UploadCVServlet" method="post" enctype="multipart/form-data">
                <!-- ALLOWED FILE TYPES (HTML side) CHANGE IDR SA: accept attribute -->
                <div class="form-group">
                    <label>Select CV File</label>
                    <input type="file" name="cvFile" accept=".pdf,.doc,.docx" required>
                </div>
                <button type="submit" class="btn-primary">Upload &amp; Save</button>
            </form>
        </div>
    </div>

    <footer class="site-footer">
        <strong>SmartCareer</strong> &bull; CV Upload &copy; 2026
    </footer>

</body>
</html>
