package com.quang.httpserver.server.Middleware;

import com.quang.httpserver.server.HttpRequest;
import java.util.Base64;

public class AuthManager {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "123";

    public static boolean isAuthenticated(HttpRequest req) {

        // Lấy header Authorization từ request
        String authHeader = req.headers.get("Authorization");

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return false;
        }

        // Lấy phần token base64 phía sau "Basic "
        String base64Credentials = authHeader.substring("Basic ".length());
        String credentials = new String(Base64.getDecoder().decode(base64Credentials));

        // credentials có dạng "username:password"
        String[] parts = credentials.split(":");
        if (parts.length != 2) {
            return false;
        }

        String user = parts[0];
        String pass = parts[1];

        return user.equals(USERNAME) && pass.equals(PASSWORD);
    }
}
