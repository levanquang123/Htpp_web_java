package com.quang.httpserver.dashboard;

import com.quang.httpserver.server.HttpServer;

public class AdminConsole {
    public static void showActiveClients() {
        System.out.println("===== Active Clients =====");
        HttpServer.activeClients.forEach(System.out::println);
    }
}
