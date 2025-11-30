package com.quang.httpserver.server;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    public String method;
    public String path;
    public Map<String, String> headers = new HashMap<>();

    public static HttpRequest parse(BufferedReader reader) throws Exception {
        HttpRequest req = new HttpRequest();

        String line = reader.readLine();
        if (line == null) return req;

        String[] parts = line.split(" ");
        req.method = parts[0];
        req.path = parts[1];

        while (!(line = reader.readLine()).isEmpty()) {
            String[] h = line.split(": ");
            req.headers.put(h[0], h[1]);
        }

        return req;
    }
}
