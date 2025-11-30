package com.quang.httpserver.server;

import com.quang.httpserver.config.ServerConfig;
import com.quang.httpserver.server.Middleware.CookieManager;
import com.quang.httpserver.utils.DateUtils;
import com.quang.httpserver.utils.FileUtils;

import java.io.File;

public class Router {

    public static HttpResponse handle(HttpRequest req) {
        try {
            String path = req.path;

            // ===== ADMIN PAGE =====
            if ("/admin".equals(path)) {
                return adminPage();
            }

            // Map "/" tới index.html
            if ("/".equals(path)) {
                path = "/index.html";
            }

            File file = new File(ServerConfig.ROOT + path);

            if (!file.exists() || !file.isFile()) {
                return HttpResponse.notFound();
            }

            // ====== CONDITIONAL GET ======
            String ifModifiedSinceHeader = req.headers.get("If-Modified-Since");

            long lastModified = file.lastModified();
            String lastModifiedHttp = DateUtils.formatHttpDate(lastModified);

            if (ifModifiedSinceHeader != null) {
                long ifModifiedSince = DateUtils.parseHttpDate(ifModifiedSinceHeader);

                if (ifModifiedSince > 0 &&
                        (lastModified / 1000) <= (ifModifiedSince / 1000)) {

                    HttpResponse res = new HttpResponse();
                    setStatus(res, "HTTP/1.1 304 Not Modified");
                    res.addHeader("Last-Modified", lastModifiedHttp);
                    res.setBody("");
                    return res;
                }
            }

            // ====== TRẢ FILE ĐẦY ĐỦ ======
            String body = FileUtils.readFileAsString(file);
            HttpResponse res = HttpResponse.okHtml(body);

            // ====== COOKIE DEMO ======
            String sessionId = CookieManager.getCookie(req, "sessionId");

            if (sessionId == null) {
                sessionId = "S" + System.currentTimeMillis();
                res.addHeader("Set-Cookie",
                        "sessionId=" + sessionId + "; Path=/; HttpOnly");
            }

            String visit = CookieManager.getCookie(req, "visitCount");
            int visitCount = (visit == null) ? 1 : (Integer.parseInt(visit) + 1);

            res.addHeader("Set-Cookie",
                    "visitCount=" + visitCount + "; Path=/");

            // ====== Last-Modified ======
            res.addHeader("Last-Modified", lastModifiedHttp);

            // ====== Content-Type ======
            res.setHeader("Content-Type",
                    FileUtils.guessContentType(file.getName()));

            return res;

        } catch (Exception e) {
            e.printStackTrace();

            HttpResponse res = new HttpResponse();
            setStatus(res, "HTTP/1.1 500 Internal Server Error");
            res.setHeader("Content-Type", "text/html");
            res.setBody("<h1>500 Internal Server Error</h1>");
            return res;
        }
    }

    private static void setStatus(HttpResponse res, String statusLine) {
        try {
            var f = HttpResponse.class.getDeclaredField("statusLine");
            f.setAccessible(true);
            f.set(res, statusLine);
        } catch (Exception ignored) {}
    }

    // ===== ADMIN PAGE HTML =====
    private static HttpResponse adminPage() {

        StringBuilder html = new StringBuilder();

        html.append("<html><head><title>Admin</title></head><body>");
        html.append("<h1>Active Clients</h1>");
        html.append("<ul>");

        for (var entry : ClientTracker.getActiveClients().entrySet()) {
            html.append("<li>")
                    .append(entry.getKey())
                    .append(" (connected at: ")
                    .append(entry.getValue())
                    .append(")</li>");
        }

        html.append("</ul>");
        html.append("<p>Total active clients: ")
                .append(ClientTracker.getActiveClients().size())
                .append("</p>");

        html.append("</body></html>");

        return HttpResponse.okHtml(html.toString());
    }
}
