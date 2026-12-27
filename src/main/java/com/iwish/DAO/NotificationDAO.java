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

        // Newest first, so a new notification lands at the top of the list.
        String sql = "SELECT * FROM NOTIFICATION WHERE USERNAME = ? ORDER BY NTF_ID DESC";

        List<Notification> notifications = new ArrayList<>();

        try (Connection con = Database.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Notification notification = new Notification();
                    notification.setText(rs.getString("text"));
                    notification.setUserName(rs.getString("username"));
                    notification.setType(rs.getString("type"));
                    notification.setIsRead(rs.getInt("is_read"));
                    notification.setVideoPath(rs.getString("video_path"));
                    notification.setWishId(rs.getInt("wish_id"));
                    notification.setItemName(rs.getString("item_name"));

                    notifications.add(notification);
                }
            }
            return notifications;
        }
    }

    public static void create(String username, String text, String type,
            String videoPath, int wishId, String itemName) throws SQLException {

        String sql = "INSERT INTO Notification (text, username, video_path, type, is_read, wish_id, item_name) "
                + "VALUES (?, ?, ?, ?, 0, ?, ?)";

        try (Connection con = Database.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, text);
            ps.setString(2, username);
            ps.setString(3, videoPath);
            ps.setString(4, type);
            ps.setInt(5, wishId);
            ps.setString(6, itemName);

            ps.executeUpdate();
        }
    }

    public static void create(String username, String text, String type,
            String videoPath) throws SQLException {

        create(username, text, type, videoPath, 0, null);
    }
}
