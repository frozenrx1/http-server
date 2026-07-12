package ru.netology.httpserver;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);
    private final Map<String, Map<String, Handler>> handlers = new ConcurrentHashMap<>();

    public void addHandler(String method, String path, Handler handler) {
        handlers.computeIfAbsent(method, key -> new ConcurrentHashMap<>()).put(path, handler);
    }

    public void listen(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket socket = serverSocket.accept();
                threadPool.submit(() -> processConnection(socket));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void processConnection(Socket socket) {
        try (socket;
             BufferedInputStream inputStream = new BufferedInputStream(socket.getInputStream());
             BufferedOutputStream responseStream = new BufferedOutputStream(socket.getOutputStream())) {
            try {
                Request request = new RequestParser().parse(inputStream);
                Handler handler = handlers.getOrDefault(request.getMethod(), Map.of()).get(request.getPath());
                if (handler == null) {
                    writeResponse(responseStream, "404 Not Found");
                    return;
                }
                handler.handle(request, responseStream);
            } catch (BadRequestException e) {
                writeResponse(responseStream, "400 Bad Request");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeResponse(BufferedOutputStream responseStream, String status) throws IOException {
        String response = "HTTP/1.1 " + status + "\r\n"
                + "Content-Length: 0\r\n"
                + "Connection: close\r\n\r\n";
        responseStream.write(response.getBytes(StandardCharsets.UTF_8));
        responseStream.flush();
    }
}
