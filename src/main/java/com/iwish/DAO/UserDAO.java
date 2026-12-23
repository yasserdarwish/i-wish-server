/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import com.iwish.Database.Database;
import com.iwish.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Yasser
 */
public class UserDAO {

    public static User register(User user) {
        String sql = "INSERT INTO Users(username, email, password, type) VALUES(?,?,?,'user')";
        User newUser = null;
        try (Connection connection = Database.getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, user.getUserName());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setString(3, user.getPassword());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                newUser = new User(resultSet.getString("username"), resultSet.getString("email"), "", "user");
            }

        } catch (SQLException ex) {
            System.getLogger(UserDAO.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return newUser;
    }

    public static User signin(User user) {
        String sq = "SELECT USERNAME, EMAIL, PASSWORD, TYPE FROM USERS WHERE EMAIL =? AND PASSWORD =?";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sq)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getPassword());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(rs.getString("USERNAME"), rs.getString("EMAIL"), rs.getString("PASSWORD"), rs.getString("TYPE"));
                }
            }
        } catch (SQLException ex) {
            System.getLogger(UserDAO.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return null;
    }
}
