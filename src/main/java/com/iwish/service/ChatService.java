package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.model.Response;
import com.iwish.network.ClientHandler;
import com.iwish.network.OnlineClients;
import java.util.Map;
import java.util.Set;
public class ChatService {
// TEMPORARY, local testing only.

private static final Map<String, Set<String>> groupMembers =
        Map.of("gift101", Set.of("omar", "nour", "sama"));
    public static Response sendPrivateMessage(
            String sender, String destination, String message) {

        ClientHandler receiver = OnlineClients.getClient(destination);

        if (receiver == null) {
            return new Response(false, "User is offline", null);
        }

        JsonObject data = new JsonObject();

        data.addProperty("event", "PRIVATE_MESSAGE_RECEIVED");
        data.addProperty("sender", sender);
        data.addProperty("message", message);

     boolean sent = receiver.sendResponse(
        new Response(true, "Incoming message", data)
);

if (sent) {
    return new Response(true, "Message forwarded", null);
}

return new Response(false, "Sending failed", null);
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
}
