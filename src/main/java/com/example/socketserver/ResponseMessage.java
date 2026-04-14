package com.example.socketserver;

public class ResponseMessage {

    private String status;
    private String message;
    private String command;
    private String timestamp;

    public ResponseMessage() {
    }

    public static ResponseMessage ok(String message, String command, String timestamp) {
        ResponseMessage response = new ResponseMessage();
        response.setStatus("OK");
        response.setMessage(message);
        response.setCommand(command);
        response.setTimestamp(timestamp);
        return response;
    }

    public static ResponseMessage error(String message) {
        ResponseMessage response = new ResponseMessage();
        response.setStatus("ERROR");
        response.setMessage(message);
        return response;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
