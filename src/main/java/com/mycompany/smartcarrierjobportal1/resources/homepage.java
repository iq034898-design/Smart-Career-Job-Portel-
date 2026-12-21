package com.mycompany.smartcareerjobportal;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "homepage", urlPatterns = {"/homepage"})
public class homepage extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        // Form se data lena (apne HTML input fields ke 'name' attribute ke mutabiq yahan naam change karein)
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        try {
            // 1. MySQL JDBC Driver load karein
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. Database Connection establish karein (Apna database naam, username aur password yahan dein)
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smartcareer", "root", "");
            
            // 3. SQL Query likhein (Apne table ka naam aur columns yahan likhein)
            String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            
            // 4. Query execute karein
            pstmt.executeUpdate();
            
            // 5. Connection close karein
            pstmt.close();
            conn.close();
            
            // Success message show karna
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html><body>");
                out.println("<h3>Data successfully saved in database!</h3>");
                out.println("</body></html>");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            try (PrintWriter out = response.getWriter()) {
                out.println("<h3>Error: " + e.getMessage() + "</h3>");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}