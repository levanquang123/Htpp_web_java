package com.quang.httpserver.server;

import com.quang.httpserver.config.ServerConfig;
import com.quang.httpserver.utils.DateUtils;
import com.quang.httpserver.utils.FileUtils;

import java.io.File;

public class Router {

    public static HttpResponse handle(HttpRequest req) {
        try {
            String path = req.path;

            if ("/".equals(path)) {
                path = "/index.html";
            }

            File file = new File(ServerConfig.ROOT + path);

            if (!file.exists() || !file.isFile()) {
                return HttpResponse.notFound();
            }

            // ====== CONDITIONAL GET ======
            String ifModifiedSinceHeader = req.headers.get("If-Modified-Since");

            long lastModified = file.lastModified();  // mili-second timestamp
            String lastModifiedHttp = DateUtils.formatHttpDate(lastModified);

            // Client có gửi If-Modified-Since?
            if (ifModifiedSinceHeader != null) {
                long ifModifiedSince = DateUtils.parseHttpDate(ifModifiedSinceHeader);

                // Nếu file CHƯA thay đổi → trả 304
                // So sánh theo giây để tránh lệch mili-giây
                if (ifModifiedSince > 0 && (lastModified / 1000) <= (ifModifiedSince / 1000)) {
                    HttpResponse res = new HttpResponse();
                    setStatus(res, "HTTP/1.1 304 Not Modified");
                    res.setHeader("Last-Modified", lastModifiedHttp);
                    res.setBody("");
                    return res;
                }

            }

            // ====== Trường hợp phải trả file đầy đủ ======
            String body = FileUtils.readFileAsString(file);
            HttpResponse res = HttpResponse.okHtml(body);

            // Gửi Last-Modified về cho browser cache
            res.setHeader("Last-Modified", lastModifiedHttp);

            // Content-Type theo file
            res.setHeader("Content-Type", FileUtils.guessContentType(file.getName()));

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
}
