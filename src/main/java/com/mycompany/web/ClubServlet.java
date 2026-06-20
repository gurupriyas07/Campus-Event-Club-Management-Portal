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

@WebServlet("/ClubServlet")
public class ClubServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ✅ SESSION CHECK
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><body>");
        out.println("<h1>Available Clubs</h1>");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            String query = "SELECT * FROM clubs";

            PreparedStatement ps = con.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>Club ID</th>");
            out.println("<th>Club Name</th>");
            out.println("<th>Description</th>");
            out.println("</tr>");

            while (rs.next()) {

                out.println("<tr>");
                out.println("<td>" + rs.getInt("club_id") + "</td>");
                out.println("<td>" + rs.getString("club_name") + "</td>");
                out.println("<td>" + rs.getString("club_description") + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");

            con.close();

            out.println("<br><a href='studentDashboard.html'>Back to Dashboard</a>");

        } catch (Exception e) {

            out.println("<h3>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace();
        }

        out.println("</body></html>");
    }
}