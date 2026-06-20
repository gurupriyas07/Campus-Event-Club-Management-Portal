package com.mycompany.web;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String role = LoginDAO.validateLogin(email, password);

        if (role != null) {

            // ✅ CREATE SESSION
            HttpSession session = request.getSession();
            session.setAttribute("userEmail", email);
            session.setAttribute("role", role);

            if (role.equalsIgnoreCase("Student")) {
                response.sendRedirect("studentDashboard.html");
            } else if (role.equalsIgnoreCase("Admin")) {
                response.sendRedirect("adminDashboard.html");
            }

        } else {
            response.getWriter().println("<h2>Invalid Login</h2>");
        }
    }
}