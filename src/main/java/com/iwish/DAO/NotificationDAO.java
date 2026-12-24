/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import com.iwish.Database.Database;
import com.iwish.model.Notification;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Yasser
 */
public class NotificationDAO {
    
    public static List<Notification> getNotifications(String username){
        String sql = "Select * From NOTIFICATION WHERE USERNAME = ?";
        
        List<Notification> notifications = new ArrayList<>();
        
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Notification notification = new Notification();
                    notification.setText(rs.getString("text"));
                    notification.setUserName(rs.getString("username"));
                    notification.setType(rs.getString("type"));
                    notification.setIsRead(rs.getInt("is_read"));

                    notifications.add(notification);
                }
            }
        } catch (SQLException ex) {
            System.getLogger(NotificationDAO.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return notifications;
    }
}
