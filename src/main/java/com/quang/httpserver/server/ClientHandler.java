package com.quang.httpserver.server;

import com.quang.httpserver.server.Middleware.AuthManager;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {
        try {
            // ===== GHI NHẬN CLIENT VỪA KẾT NỐI =====
            ClientTracker.addClient(client);

            InputStream input = client.getInputStream();
            OutputStream output = client.getOutputStream();

            BufferedReader in = new BufferedReader(new InputStreamReader(input));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(output));

            // ==== Parse HTTP Request ====
            HttpRequest request = HttpRequest.parse(in);
            if (request == null) {
                client.close();
                return;
            }

            // ==== Basic Authentication ====
            if (!AuthManager.isAuthenticated(request)) {
                HttpResponse unauthorized = HttpResponse.unauthorized();
                out.write(unauthorized.build());
                out.flush();
                client.close();
                return;
            }

            // ==== Route xử lý request ====
            HttpResponse response = Router.handle(request);

            // ==== Send Response ====
            out.write(response.build());
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // ===== XÓA CLIENT KHỎI DANH SÁCH KẾT NỐI =====
            ClientTracker.removeClient(client);

            try {
                client.close();
            } catch (Exception ignored) {}
        }
    }
}
