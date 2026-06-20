package com.mycompany.web;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AddEventServlet")
public class AddEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String eventName = request.getParameter("event_name");
        String eventDate = request.getParameter("event_date");
        String eventDescription = request.getParameter("event_description");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            String query =
                    "INSERT INTO events(event_name, event_date, event_description) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, eventName);
            ps.setString(2, eventDate);
            ps.setString(3, eventDescription);

            int i = ps.executeUpdate();

            con.close();

            if (i > 0) {
                response.sendRedirect("EventServlet");
            } else {
                response.getWriter().println("<h3>Failed to add event</h3>");
            }

        } catch (Exception e) {
            response.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}