package com.mycompany.web;

import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet("/MyEventsServlet")
public class MyEventsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><body>");
        out.println("<h1>My Registered Events</h1>");

        HttpSession session = request.getSession();
        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            response.sendRedirect("login.html");
            return;
        }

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

            ResultSet userRs = userPs.executeQuery();

            int userId = 0;

            if (userRs.next()) {
                userId = userRs.getInt("user_id");
            }

            // STEP 2: fetch events for user
            String query =
                    "SELECT e.event_id, e.event_name, e.event_date, e.event_description " +
                    "FROM events e " +
                    "JOIN event_registrations r ON e.event_id = r.event_id " +
                    "WHERE r.user_id = ?";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Event ID</th>");
            out.println("<th>Event Name</th>");
            out.println("<th>Date</th>");
            out.println("<th>Description</th>");
            out.println("</tr>");

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("event_id") + "</td>");
                out.println("<td>" + rs.getString("event_name") + "</td>");
                out.println("<td>" + rs.getString("event_date") + "</td>");
                out.println("<td>" + rs.getString("event_description") + "</td>");
                out.println("</tr>");
            }

            if (!hasData) {
                out.println("<tr><td colspan='4'>No events registered</td></tr>");
            }

            out.println("</table>");

            out.println("<br><a href='studentDashboard.html'>Back to Dashboard</a>");

            con.close();

        } catch (Exception e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }

        out.println("</body></html>");
    }
}