package com.mycompany.web;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginDAO {

    public static String validateLogin(String email, String password) {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/campus_portal",
                    "root",
                    "Guru@2004"
            );

            String query =
                    "SELECT role FROM users WHERE email=? AND password=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String role = rs.getString("role");

                con.close();

                return role;
            }

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }
}