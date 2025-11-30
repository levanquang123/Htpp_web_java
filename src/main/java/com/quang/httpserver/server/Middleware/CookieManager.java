package com.quang.httpserver.server.Middleware;

import com.quang.httpserver.server.HttpRequest;

public class CookieManager {

    public static boolean hasCookie(HttpRequest req, String cookieName) {
        String cookieHeader = req.headers.get("Cookie");
        if (cookieHeader == null) return false;

        String[] cookies = cookieHeader.split(";");
        for (String ck : cookies) {
            String[] kv = ck.trim().split("=");
            if (kv.length == 2 && kv[0].equals(cookieName)) {
                return true;
            }
        }
        return false;
    }
}
