package com.mycompany.wishiserver.network;

public class Response {

    private String action;
    private boolean success;
    private String message;
    private String data;

    public Response() {
    }

    public Response(boolean success, String message, String data) {
        this(null, success, message, data);
    }

    public Response(String action, boolean success, String message, String data) {
        this.action = action;
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
