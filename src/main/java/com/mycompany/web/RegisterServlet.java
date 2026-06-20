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

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("full_name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            // Check if email already exists
            String checkQuery = "SELECT * FROM users WHERE email = ?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);
            checkPs.setString(1, email);

            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {

                response.getWriter().println(
                        "<h2 style='color:red;'>Email already registered!</h2>" +
                        "<a href='register.html'>Try Again</a>"
                );

                con.close();
                return;
            }

            // Insert new student
            String insertQuery =
                    "INSERT INTO users(full_name, email, password, department, role) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(insertQuery);

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, department);
            ps.setString(5, "Student");

            int i = ps.executeUpdate();

            con.close();

            if (i > 0) {

                response.getWriter().println(
                        "<h2 style='color:green;'>Registration Successful!</h2>" +
                        "<a href='login.html'>Go to Login</a>"
                );

            } else {

                response.getWriter().println("<h2>Registration Failed!</h2>");
            }

        } catch (Exception e) {

            response.getWriter().println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}