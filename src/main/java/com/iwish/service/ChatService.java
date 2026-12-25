package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Response;
import com.iwish.network.ClientHandler;
import com.iwish.network.OnlineClients;
import java.util.Map;
import java.util.Set;
import com.iwish.DAO.ChatDAO;
import com.iwish.DAO.FriendshipDAO;
import java.sql.SQLException;
import com.iwish.util.JsonUtil;

public class ChatService {
// TEMPORARY, local testing only.

    private static final Map<String, Set<String>> groupMembers
            = Map.of("gift101", Set.of("omar", "nour", "sama"));

    public static Response sendPrivateMessage(
            String sender, String destination, String message) {

        try {

            boolean isFriend = FriendshipDAO.getFriends(sender)
                    .stream()
                    .anyMatch(friend
                            -> destination.equals(friend.getUserName()));

            if (!isFriend) {
                return new Response(false, "Not an accepted friend", null);
            }

            int chatId = ChatDAO.getOrCreatePrivateChat(
                    sender, destination
            );

            int messageId = ChatDAO.saveMessage(
                    chatId, sender, message
            );

            JsonObject data = new JsonObject();

            data.addProperty("event", "PRIVATE_MESSAGE_RECEIVED");
            data.addProperty("sender", sender);
            data.addProperty("message", message);
            data.addProperty("messageId", messageId);

            ClientHandler receiver = OnlineClients.getClient(destination);

            boolean delivered = receiver != null
                    && receiver.sendResponse(
                            new Response(true, "Incoming message", data)
                    );

            JsonObject result = new JsonObject();
            result.addProperty("messageId", messageId);

            return new Response(
                    true,
                    delivered ? "Message forwarded" : "Message saved",
                    result
            );

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new Response(false, "Could not save message", null);
        }
    }

    public static Response sendGroupMessage(
            String sender, String groupId, String message) {

        Set<String> members = groupMembers.get(groupId);

        if (members == null || !members.contains(sender)) {
            return new Response(false, "Invalid group or membership", null);
        }

        JsonObject data = new JsonObject();

        data.addProperty("event", "GROUP_MESSAGE_RECEIVED");
        data.addProperty("groupId", groupId);
        data.addProperty("sender", sender);
        data.addProperty("message", message);

        int forwardedCount = 0;

        for (String member : members) {

            if (member.equals(sender)) {
                continue;
            }

            ClientHandler receiver = OnlineClients.getClient(member);

            if (receiver != null) {

                if (receiver.sendResponse(
                        new Response(true, "Incoming group message", data))) {

                    forwardedCount++;
                }
            }
        }

        return new Response(
                forwardedCount > 0,
                "Message forwarded to " + forwardedCount + " members",
                null
        );
    }

    public static Response getPrivateMessages(
            String username, String friendUsername) {

        try {

            boolean isFriend = FriendshipDAO.getFriends(username)
                    .stream()
                    .anyMatch(friend
                            -> friendUsername.equals(friend.getUserName()));

            if (!isFriend) {
                return new Response(false, "Not an accepted friend", null);
            }

            JsonObject data = new JsonObject();

            data.add("messages", JsonUtil.toJsonTree(
                    ChatDAO.getPrivateMessages(username, friendUsername)
            ));

            return new Response(
                    true, "Messages retrieved successfully", data
            );

        } catch (SQLException ex) {
            ex.printStackTrace();
            return new Response(false, "Could not retrieve messages", null);
        }
    }
}
