package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Response;
import com.iwish.network.ClientHandler;
import com.iwish.network.OnlineClients;
import java.util.Set;
import com.iwish.DAO.ChatDAO;
import com.iwish.DAO.FriendshipDAO;
import java.sql.SQLException;
import com.iwish.util.JsonUtil;
import java.util.List;
import com.iwish.model.ChatMessage;

public class ChatService {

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

            ChatMessage savedMessage = ChatDAO.saveMessage(
                    chatId, sender, message
            );

            int messageId = savedMessage.getMessageId();
            JsonObject data = new JsonObject();

            data.addProperty("event", "PRIVATE_MESSAGE_RECEIVED");
            data.addProperty("sender", sender);
            data.addProperty("message", message);
            data.addProperty("messageId", messageId);
            data.addProperty("sentAt", savedMessage.getSentAt());
            ClientHandler receiver = OnlineClients.getClient(destination);

            boolean delivered = receiver != null
                    && receiver.sendResponse(
                            new Response(true, "Incoming message", data)
                    );

            JsonObject result = new JsonObject();
            result.addProperty("messageId", messageId);
            result.addProperty("sentAt", savedMessage.getSentAt());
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

        try {
            int chatId = Integer.parseInt(groupId);

            List<String> members
                    = ChatDAO.getGiftMembers(chatId, sender);

            if (!members.contains(sender)) {
                return new Response(
                        false, "Invalid group or membership", null);
            }

            ChatMessage savedMessage = ChatDAO.saveMessage(
                    chatId, sender, message
            );

            int messageId = savedMessage.getMessageId();

            JsonObject data = new JsonObject();

            data.addProperty("event", "GROUP_MESSAGE_RECEIVED");
            data.addProperty("groupId", String.valueOf(chatId));
            data.addProperty("sender", sender);
            data.addProperty("message", message);
            data.addProperty("messageId", messageId);
            data.addProperty("sentAt", savedMessage.getSentAt());
            for (String member : members) {

                if (member.equals(sender)) {
                    continue;
                }

                ClientHandler receiver
                        = OnlineClients.getClient(member);

                if (receiver != null) {
                    receiver.sendResponse(
                            new Response(true,
                                    "Incoming group message", data));
                }
            }

            JsonObject result = new JsonObject();
            result.addProperty("messageId", messageId);
            result.addProperty("sentAt", savedMessage.getSentAt());
            return new Response(true, "Message saved", result);

        } catch (NumberFormatException ex) {

            return new Response(false, "Invalid group ID", null);

        } catch (SQLException ex) {

            ex.printStackTrace();
            return new Response(false, "Could not save message", null);
        }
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

    public static Response getGiftChats(String username) {

        try {
            ChatDAO.synchronizeGiftChats(username);

            JsonObject data = new JsonObject();

            data.add("groups",
                    JsonUtil.toJsonTree(
                            ChatDAO.getGiftChats(username)));

            return new Response(true, "Groups retrieved", data);

        } catch (SQLException ex) {

            ex.printStackTrace();
            return new Response(false, "Could not load groups", null);
        }
    }

    public static Response getGroupMessages(
            String username, String groupId) {

        try {
            int chatId = Integer.parseInt(groupId);

            JsonObject data = new JsonObject();

            data.add("messages",
                    JsonUtil.toJsonTree(
                            ChatDAO.getGroupMessages(chatId, username)));

            return new Response(true, "Messages retrieved", data);

        } catch (NumberFormatException | SecurityException ex) {

            return new Response(
                    false, "Invalid group or membership", null);

        } catch (SQLException ex) {

            ex.printStackTrace();
            return new Response(false, "Could not load messages", null);
        }
    }
}
