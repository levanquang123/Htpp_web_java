package com.quang.httpserver.server;

public class HttpResponse {
    private String status;
    private String body;
    private String headers;

    public static HttpResponse ok(String html) {
        HttpResponse res = new HttpResponse();
        res.status = "HTTP/1.1 200 OK";
        res.body = html;
        res.headers = "Content-Type: text/html\r\n";
        return res;
    }

    public static HttpResponse unauthorized() {
        HttpResponse res = new HttpResponse();
        res.status = "HTTP/1.1 401 Unauthorized";
        res.headers = "WWW-Authenticate: Basic\r\n";
        res.body = "<h1>401 Unauthorized</h1>";
        return res;
    }

    public String build() {
        return status + "\r\n" +
                headers +
                "Content-Length: " + body.length() + "\r\n\r\n" +
                body;
    }
}
