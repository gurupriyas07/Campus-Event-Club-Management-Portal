package com.mycompany.web;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/RegisterEventServlet")
public class RegisterEventServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        String eventIdStr = request.getParameter("eventId");

        // ✅ FIX 1: SESSION CHECK (SAFE)
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect("login.html");
            return;
        }

        // ❌ FIX 2: validate eventId
        if (eventIdStr == null || eventIdStr.isEmpty()) {
            response.getWriter().println("<h3>Invalid Event ID</h3>");
            return;
        }

        String email = (String) session.getAttribute("userEmail");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            // STEP 1: get user_id from email
            String userQuery = "SELECT user_id FROM users WHERE email=?";
            PreparedStatement userPs = con.prepareStatement(userQuery);
            userPs.setString(1, email);

            ResultSet rs = userPs.executeQuery();

            int userId = -1;

            if (rs.next()) {
                userId = rs.getInt("user_id");
            }

            // ❌ FIX 3: if user not found
            if (userId == -1) {
                response.getWriter().println("<h3>User not found</h3>");
                return;
            }

            int eventId = Integer.parseInt(eventIdStr);

            // STEP 2: check duplicate registration
            String checkQuery = "SELECT * FROM event_registrations WHERE user_id=? AND event_id=?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);
            checkPs.setInt(1, userId);
            checkPs.setInt(2, eventId);

            ResultSet checkRs = checkPs.executeQuery();

            if (checkRs.next()) {

                response.getWriter().println(
                        "<h3 style='color:red;'>Already Registered for this event!</h3>" +
                        "<a href='EventServlet'>Back to Events</a>"
                );

            } else {

                // STEP 3: insert registration
                String insertQuery = "INSERT INTO event_registrations(user_id, event_id) VALUES (?, ?)";
                PreparedStatement ps = con.prepareStatement(insertQuery);

                ps.setInt(1, userId);
                ps.setInt(2, eventId);

                ps.executeUpdate();

                // ✅ redirect after success
                response.sendRedirect("EventServlet");
            }

            con.close();

        } catch (Exception e) {
            response.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}