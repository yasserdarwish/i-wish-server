package com.iwish.network;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OnlineClients {

    private static final Map<String, ClientHandler> onlineClients
            = new ConcurrentHashMap<>();

    public static boolean register(String username, ClientHandler handler) {
        return onlineClients.putIfAbsent(username, handler) == null;
    }

    public static ClientHandler getClient(String username) {
        return onlineClients.get(username);
    }

    public static void remove(String username, ClientHandler handler) {
        onlineClients.remove(username, handler);
    }
}
