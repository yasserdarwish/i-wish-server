package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.DAO.FriendshipDAO;
import com.iwish.model.Friendship;
import com.iwish.model.Response;
import com.iwish.model.User;
import com.iwish.util.JsonUtil;

import java.sql.SQLException;
import java.util.List;

public class FriendshipService {

    // Send friendship request
    public static Response sendRequest(String requester, String receiver)
            throws SQLException {

        if (requester == null || receiver == null
                || requester.isBlank() || receiver.isBlank()) {

            return new Response(false, "Invalid usernames", null);
        }

        if (requester.equalsIgnoreCase(receiver)) {
            return new Response(false,
                    "You cannot send a friend request to yourself", null);
        }

        if (FriendshipDAO.exists(requester, receiver)) {
            return new Response(false,
                    "Friendship request already exists", null);
        }

        Friendship friendship = new Friendship(
                requester, receiver, "pending"
        );

        boolean result = FriendshipDAO.sendRequest(friendship);

        if (result) {
            return new Response(true, "Friend request sent successfully", null);
        }

        return new Response(false, "Failed to send friend request", null);
    }

    // Accept friendship request
    public static Response acceptRequest(String requester, String receiver)
            throws SQLException {

        boolean result = FriendshipDAO.updateStatus(
                requester, receiver, "ACCEPTED"
        );

        return new Response(result,
                result ? "Friend request accepted" : "Request not found",
                null);
    }

    // Reject friendship request
    public static Response rejectRequest(String requester, String receiver)
            throws SQLException {

        boolean result = FriendshipDAO.updateStatus(
                requester, receiver, "REJECTED"
        );

        return new Response(result,
                result ? "Friend request rejected" : "Request not found",
                null);
    }

    // Remove friendship
    public static Response removeFriendship(String requester, String receiver)
            throws SQLException {

        boolean result = FriendshipDAO.deleteFriendship(requester, receiver);

        return new Response(result,
                result ? "Friendship removed successfully" : "Friendship not found",
                null);
    }

    // Get all friends of a user
    public static Response getFriends(String username) throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        List<User> friends = FriendshipDAO.getFriends(username);

        JsonObject data = new JsonObject();
        data.add("friends", JsonUtil.toJsonTree(friends));

        return new Response(true, "Friends retrieved successfully", data);
    }
    // Get all friends of a user
    public static Response getNotFriends(String username, String searchTerm) throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        List<User> notFriends = FriendshipDAO.findNotFriends(username,searchTerm);

        JsonObject data = new JsonObject();
        data.add("notFriends", JsonUtil.toJsonTree(notFriends));

        return new Response(true, "Not Friends retrieved successfully", data);
    }
    // Get pending friend requests

    public static Response getFriendRequests(String username)
            throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        List<User> requests = FriendshipDAO.getFriendRequests(username);

        JsonObject data = new JsonObject();

        data.add("requests", JsonUtil.toJsonTree(requests));

        return new Response(
                true,
                "Friend requests retrieved successfully",
                data
        );
    }
    
    
}
