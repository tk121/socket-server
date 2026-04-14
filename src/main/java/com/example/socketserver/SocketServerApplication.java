package com.example.socketserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketServerApplication {

    private static final int DEFAULT_READ_TIMEOUT_MILLIS = 30000;
    private static final String DEFAULT_BIND_ADDRESS = "0.0.0.0";

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar socket-server-1.0.0.jar <port> [readTimeoutMillis]");
            System.exit(1);
        }

        int port = parsePort(args[0]);
        int readTimeoutMillis = parseReadTimeout(args);

        System.out.println("[INFO] Starting socket server");
        System.out.println("[INFO] bindAddress=" + DEFAULT_BIND_ADDRESS);
        System.out.println("[INFO] port=" + port);
        System.out.println("[INFO] readTimeoutMillis=" + readTimeoutMillis);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[INFO] Server started. Waiting for connections...");

            while (true) {
                Socket socket = serverSocket.accept();
                socket.setSoTimeout(readTimeoutMillis);

                Thread worker = new Thread(new RequestHandler(socket), "client-handler-" + socket.getPort());
                worker.start();
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Server failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int parsePort(String portText) {
        try {
            int port = Integer.parseInt(portText);
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("port out of range");
            }
            return port;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid port: " + portText, e);
        }
    }

    private static int parseReadTimeout(String[] args) {
        if (args.length < 2) {
            return DEFAULT_READ_TIMEOUT_MILLIS;
        }
        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return DEFAULT_READ_TIMEOUT_MILLIS;
        }
    }
}
