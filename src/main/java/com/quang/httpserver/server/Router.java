package com.quang.httpserver.server;

public class Router {

    public static HttpResponse handle(HttpRequest req) {
        if (req.path.equals("/")) {
            return HttpResponse.ok("<h1>Welcome to Quang's HTTP Server</h1>");
        }

        if (req.path.equals("/hello")) {
            return HttpResponse.ok("<h1>Hello Client!</h1>");
        }

        return HttpResponse.ok("<h1>404 Not Found</h1>");
    }
}
