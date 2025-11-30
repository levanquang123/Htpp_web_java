package com.quang.httpserver.server;

import com.quang.httpserver.config.ServerConfig;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class HttpServer {

    private ServerSocket serverSocket;
    private volatile boolean running = false;   // Cho phép stop server
    public static List<String> activeClients = new ArrayList<>();

    private final int port;

    public HttpServer(int port) {
        this.port = port;
    }

    // =============================
    //          START SERVER
    // =============================
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;

            System.out.println("HTTP Server running on port " + port);

            while (running) {
                try {
                    Socket client = serverSocket.accept();

                    String clientInfo = client.getInetAddress().getHostAddress()
                            + ":" + client.getPort();

                    synchronized (activeClients) {
                        activeClients.add(clientInfo);
                    }

                    ClientHandler handler = new ClientHandler(client);
                    new Thread(handler).start();

                } catch (Exception ignore) {
                    // Nếu server stop() thì accept() sẽ ném lỗi —> không làm gì
                }
            }

        } catch (Exception e) {
            System.out.println("Server stopped or failed to start: " + e.getMessage());
        }
    }

    // =============================
    //           STOP SERVER
    // =============================
    public void stop() {
        try {
            running = false;

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            synchronized (activeClients) {
                activeClients.clear();
            }

            System.out.println("HTTP Server stopped.");

        } catch (Exception e) {
            System.out.println("Error stopping server: " + e.getMessage());
        }
    }
}
