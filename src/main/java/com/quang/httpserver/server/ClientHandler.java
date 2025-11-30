package com.quang.httpserver.server;

import com.quang.httpserver.server.Middleware.AuthManager;
import com.quang.httpserver.server.Middleware.CookieManager;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket client;

    public ClientHandler(Socket socket) {
        this.client = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            BufferedWriter out = new BufferedWriter(
                    new OutputStreamWriter(client.getOutputStream()));

            // Parse request thô
            HttpRequest request = HttpRequest.parse(in);

            // Kiểm tra login
            if (!AuthManager.isAuthenticated(request)) {
                HttpResponse response = HttpResponse.unauthorized();
                out.write(response.build());
                out.flush();
                client.close();
                return;
            }

            // Xử lý route
            HttpResponse response = Router.handle(request);
            out.write(response.build());
            out.flush();

            client.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
