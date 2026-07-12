package ru.netology.httpserver;

import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        Server server = new Server();
        server.addHandler("GET", "/messages", (request, responseStream) -> {
            byte[] body = "Hello from server".getBytes(StandardCharsets.UTF_8);
            responseStream.write(("HTTP/1.1 200 OK\r\n"
                    + "Content-Type: text/plain; charset=UTF-8\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Connection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            responseStream.write(body);
            responseStream.flush();
        });
        server.listen(9999);
    }
}
