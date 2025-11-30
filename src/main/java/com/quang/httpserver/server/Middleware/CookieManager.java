package com.quang.httpserver.server.Middleware;

import com.quang.httpserver.server.HttpRequest;

import java.util.HashMap;
import java.util.Map;

public class CookieManager {

    // Parse Cookie header thành map: name -> value
    public static Map<String, String> parseCookies(HttpRequest req) {
        Map<String, String> map = new HashMap<>();

        String cookieHeader = req.headers.get("Cookie");
        if (cookieHeader == null) return map;

        String[] cookies = cookieHeader.split(";");
        for (String ck : cookies) {
            String[] kv = ck.trim().split("=");
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }

        return map;
    }

    // Helper: lấy cookie theo tên
    public static String getCookie(HttpRequest req, String name) {
        return parseCookies(req).get(name);
    }
}
