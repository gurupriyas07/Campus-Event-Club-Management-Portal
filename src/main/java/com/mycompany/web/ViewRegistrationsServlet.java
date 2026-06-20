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

@WebServlet("/ViewRegistrationsServlet")
public class ViewRegistrationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><body>");
        out.println("<h1>Event Registrations</h1>");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            String query =
                "SELECT r.reg_id, r.user_id, e.event_name, e.event_date " +
                "FROM event_registrations r " +
                "JOIN events e ON r.event_id = e.event_id " +
                "ORDER BY r.reg_id";

            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Registration ID</th>");
            out.println("<th>User ID</th>");
            out.println("<th>Event Name</th>");
            out.println("<th>Event Date</th>");
            out.println("</tr>");

            boolean hasData = false;

            while (rs.next()) {

                hasData = true;

                out.println("<tr>");
                out.println("<td>" + rs.getInt("reg_id") + "</td>");
                out.println("<td>" + rs.getInt("user_id") + "</td>");
                out.println("<td>" + rs.getString("event_name") + "</td>");
                out.println("<td>" + rs.getString("event_date") + "</td>");
                out.println("</tr>");
            }

            if (!hasData) {
                out.println("<tr>");
                out.println("<td colspan='4'>No registrations found</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            out.println("<br><a href='adminDashboard.html'>Back to Dashboard</a>");

            con.close();

        } catch (Exception e) {

            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }

        out.println("</body></html>");
    }
}