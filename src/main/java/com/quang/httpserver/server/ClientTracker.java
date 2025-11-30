package com.quang.httpserver.server;

import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientTracker {

    // Key = ip:port, Value = time string
    private static final Map<String, String> activeClients = new ConcurrentHashMap<>();

    public static void addClient(Socket socket) {
        String key = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        String time = java.time.LocalTime.now().toString();
        activeClients.put(key, time);
    }

    public static void removeClient(Socket socket) {
        String key = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        activeClients.remove(key);
    }

    public static Map<String, String> getActiveClients() {
        return activeClients;
    }
}
