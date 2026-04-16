package com.github.hueneburg.noliblib.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import com.github.hueneburg.noliblib.server.request.IllegalRequestException;
import com.github.hueneburg.noliblib.server.request.NoLengthException;
import com.github.hueneburg.noliblib.server.request.Request;

class App {
    private final int BUFFER_SIZE = 5000;

    private final int port;

    private App(final int port) {
        this.port = port;
    }

    private void run() throws IOException {
        System.out.println("Server started at :" + port);
        try (final var server = new ServerSocket(port)) {
            while (true) { 
                final var client = server.accept();
                Thread.ofVirtual().start(() -> handleClient(client));
            }
        }
    }

    private void handleClient(final Socket socket) {
        System.err.println("handling client");
        try (socket) {
            byte[] bytes = new byte[BUFFER_SIZE];
            var from = 0;
            final var builder = new StringBuilder();
            int read;
            do { 
                read = socket.getInputStream().read(bytes);
                System.err.println("read done " + read);
                builder.append(new String(bytes));
            } while (read == BUFFER_SIZE);
            final var s = builder.toString();
            System.out.println(s);
            try {
                System.out.println(Request.from(s).toString());
            } catch (NoLengthException | IllegalRequestException e) {
                e.printStackTrace();
                try (final var out = socket.getOutputStream()) {
                    out.write("HTTP/1.1 500 Server Error\r\n\r\n".getBytes());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        final var app = new App(8080);
        app.run();
    }
}
