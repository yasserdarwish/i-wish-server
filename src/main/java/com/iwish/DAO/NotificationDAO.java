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

    public static List<Notification> getNotifications(String username) throws SQLException {
        String sql = "Select * From NOTIFICATION WHERE USERNAME = ? ORDER BY NTF_ID DESC";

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
                    notification.setVideoPath(rs.getString("video_path"));
                    notifications.add(notification);
                }
            }
            return notifications;
        }

    }

    public static void create(String username, String text, String type, String videoPath) throws SQLException {

        String sql = "INSERT INTO Notification (text, username, video_path, type, is_read) "
                + "VALUES (?, ?, ?, ?, 0)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, text);
            ps.setString(2, username);
            ps.setString(3, videoPath);
            ps.setString(4, type);
            ps.executeUpdate();
        }
    }
}
