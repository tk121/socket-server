package com.example.socketserver;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RequestHandler implements Runnable {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DateTimeFormatter REQUEST_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd HH:mm:ss");

    private final Socket socket;

    public RequestHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        String client = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();

        try (
                Socket autoCloseSocket = socket;
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
        ) {
            System.out.println("[INFO] Connected: " + client);

            String line = reader.readLine();

            if (line == null || line.trim().isEmpty()) {
                writeResponse(writer, ResponseMessage.error("Empty request"));
                System.out.println("[WARN] Empty request from " + client);
                return;
            }

            System.out.println("[INFO] Raw request from " + client + " : " + line);

            RequestMessage request = OBJECT_MAPPER.readValue(line, RequestMessage.class);
            validate(request);

            System.out.println("[INFO] Parsed request: command=" + request.getCommand()
                    + ", timestamp=" + request.getTimestamp());

            ResponseMessage response = ResponseMessage.ok(
                    "received",
                    request.getCommand(),
                    request.getTimestamp()
            );

            writeResponse(writer, response);

        } catch (Exception e) {
            try (
                    BufferedWriter writer = new BufferedWriter(
                            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
            ) {
                writeResponse(writer, ResponseMessage.error(e.getMessage()));
            } catch (Exception ignored) {
            }

            System.err.println("[ERROR] Request handling failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("[INFO] Disconnected: " + client);
        }
    }

    private void validate(RequestMessage request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is null");
        }
        if (request.getCommand() == null || request.getCommand().trim().isEmpty()) {
            throw new IllegalArgumentException("command is required");
        }
        if (request.getTimestamp() == null || request.getTimestamp().trim().isEmpty()) {
            throw new IllegalArgumentException("timestamp is required");
        }

        LocalDateTime.parse(request.getTimestamp(), REQUEST_TIME_FORMAT);
    }

    private void writeResponse(BufferedWriter writer, ResponseMessage response) throws Exception {
        String json = OBJECT_MAPPER.writeValueAsString(response);
        writer.write(json);
        writer.newLine();
        writer.flush();
    }
}
