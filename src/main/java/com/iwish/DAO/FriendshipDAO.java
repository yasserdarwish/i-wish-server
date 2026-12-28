/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

/**
 *
 * @author malak
 */
import com.iwish.model.Friendship;
import static com.iwish.Database.Database.getConnection;
import com.iwish.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FriendshipDAO {

    // Send a friendship request
    public static boolean sendRequest(Friendship friendship) throws SQLException {

        String sql = " INSERT INTO Friendship (requester, receiver, status) VALUES (?, ?, ?)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, friendship.getRequester());
            ps.setString(2, friendship.getReceiver());
            ps.setString(3, friendship.getStatus());

            return ps.executeUpdate() > 0;
        }
    }
    
    // Update request status
    public static boolean updateStatus(String requester,
            String receiver,
            String status) throws SQLException {

        String sql = "UPDATE Friendship SET status = ? WHERE requester = ?  AND receiver = ? AND status = 'pending'";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, requester);
            ps.setString(3, receiver);

            return ps.executeUpdate() > 0;
        }
    }

    // Delete a friendship
    public static boolean deleteFriendship(String requester,
            String receiver) throws SQLException {

        String sql = "DELETE FROM Friendship WHERE "
                + "(requester = ? AND receiver = ?) "
                + "OR (requester = ? AND receiver = ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, requester);
            ps.setString(2, receiver);
            ps.setString(3, receiver);
            ps.setString(4, requester);
            return ps.executeUpdate() > 0;
        }
    }

    public static List<User> getFriends(String username) throws SQLException {

        List<User> friends = new ArrayList<>();

        String sql = "SELECT u.username, u.email, u.type "
                + "FROM Users u "
                + "JOIN Friendship f "
                + "ON u.username = CASE "
                + "WHEN f.requester = ? THEN f.receiver "
                + "ELSE f.requester END "
                + "WHERE (f.requester = ? OR f.receiver = ?) "
                + "AND f.status = 'accepted'";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    User user = new User();

                    user.setUserName(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setUserType(rs.getString("type"));

                    friends.add(user);
                }
            }
        }

        return friends;
    }

    // Check whether a relationship already exists in either direction
    public static boolean exists(String user1, String user2)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM Friendship WHERE (requester = ? AND receiver = ?) OR (requester = ? AND receiver = ?)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user1);
            ps.setString(2, user2);
            ps.setString(3, user2);
            ps.setString(4, user1);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public static List<User> getFriendRequests(String username)
            throws SQLException {

        List<User> requests = new ArrayList<>();

        String sql = "SELECT u.username, u.email, u.type "
                + "FROM Users u "
                + "JOIN Friendship f "
                + "ON u.username = f.requester "
                + "WHERE f.receiver = ? "
                + "AND f.status = 'pending'";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    User user = new User();

                    user.setUserName(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setUserType(rs.getString("type"));

                    requests.add(user);
                }
            }
        }

        return requests;
    }
    public static List<User> findNotFriends(String currentUsername, String searchTerm)
        throws SQLException {

    List<User> users = new ArrayList<>();

    String sql = "SELECT u.username, u.email, u.type "
            + "FROM Users u "
            + "WHERE LOWER(u.username) <> LOWER(?) "
            + "AND NOT EXISTS ("
            + "    SELECT 1 FROM Friendship f "
            + "    WHERE (f.requester = u.username AND f.receiver = ?) "
            + "       OR (f.requester = ? AND f.receiver = u.username)"
            + ") "
            + "AND (LOWER(u.username) LIKE ? OR LOWER(u.email) LIKE ?)";

    try (Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

        String search = "%" + (searchTerm == null
                ? ""
                : searchTerm.trim().toLowerCase()) + "%";

        ps.setString(1, currentUsername);
        ps.setString(2, currentUsername);
        ps.setString(3, currentUsername);
        ps.setString(4, search);
        ps.setString(5, search);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                User user = new User();

                user.setUserName(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setUserType(rs.getString("type"));

                users.add(user);
            }
        }
    }

    return users;
}
}
