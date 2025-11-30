package com.quang.httpserver.server;

import com.quang.httpserver.config.ServerConfig;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class HttpServer {
    private final int PORT = ServerConfig.PORT;
    public static List<String> activeClients = new ArrayList<>();

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("HTTP Server running on port " + PORT);

            while (true) {
                Socket client = serverSocket.accept();

                String clientInfo = client.getInetAddress().getHostAddress()
                        + ":" + client.getPort();
                activeClients.add(clientInfo);

                ClientHandler handler = new ClientHandler(client);
                new Thread(handler).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
