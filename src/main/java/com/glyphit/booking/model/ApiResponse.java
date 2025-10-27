// src/main/java/com/glyphit/inventory/model/ApiResponse.java
package com.glyphit.booking.model;

import java.util.Map;

public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;
    private Map<String, String> errors;

    // Success constructor
    public ApiResponse(String status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.errors = null;
    }

    // Error constructor
    public ApiResponse(String status, String message, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.data = null;
        this.errors = errors;
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public Map<String, String> getErrors() { return errors; }
}
