package com.quang.httpserver.server;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {

    private String statusLine;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private String body = "";

    // ==== factory methods ====

    public static HttpResponse okHtml(String html) {
        HttpResponse res = new HttpResponse();
        res.statusLine = "HTTP/1.1 200 OK";
        res.body = html;
        res.headers.put("Content-Type", "text/html; charset=UTF-8");
        return res;
    }

    public static HttpResponse unauthorized() {
        HttpResponse res = new HttpResponse();
        res.statusLine = "HTTP/1.1 401 Unauthorized";
        res.body = "<h1>401 Unauthorized</h1>";
        res.headers.put("Content-Type", "text/html; charset=UTF-8");
        // Kích hoạt Basic Auth popup
        res.headers.put("WWW-Authenticate", "Basic");
        return res;
    }

    public static HttpResponse notFound() {
        HttpResponse res = new HttpResponse();
        res.statusLine = "HTTP/1.1 404 Not Found";
        res.body = "<h1>404 Not Found</h1>";
        res.headers.put("Content-Type", "text/html; charset=UTF-8");
        return res;
    }

    // ==== setters ====

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public void setBody(String body) {
        this.body = body;
    }

    // ==== build raw HTTP string ====

    public String build() {
        if (body == null) body = "";
        StringBuilder sb = new StringBuilder();
        sb.append(statusLine).append("\r\n");

        // Tự động thêm Content-Length
        headers.put("Content-Length",
                String.valueOf(body.getBytes(StandardCharsets.UTF_8).length));

        for (Map.Entry<String, String> e : headers.entrySet()) {
            if (e.getKey().contains("_")) {
                // value đã có dạng "Header-Name: value"
                sb.append(e.getValue()).append("\r\n");
            } else {
                sb.append(e.getKey()).append(": ").append(e.getValue()).append("\r\n");
            }

        }

        sb.append("\r\n");  // kết thúc header
        sb.append(body);

        return sb.toString();
    }

    public void addHeader(String name, String value) {
        headers.put(name + "_" + headers.size(), name + ": " + value);
    }

}
