package com.smartcareer;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {
    // LOGOUT CODE - idr sa change hoga: redirect page (neeche login.html)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Session khatam karna (change ki zaroorat nahi)
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        
        // REDIRECT CHANGE IDR SA: logout ke baad kaunsa page khule
        response.sendRedirect("login.html");
    }
}