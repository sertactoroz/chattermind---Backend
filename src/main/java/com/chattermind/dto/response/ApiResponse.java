package com.chattermind.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private ApiError error;
    private String timestamp;

    public ApiResponse() {}

    public ApiResponse(boolean success, T data, ApiError error, String timestamp) {
        this.success = success;
        this.data = data;
        this.error = error;
        this.timestamp = timestamp;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, Instant.now().toString());
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(false, null, new ApiError(message, status), Instant.now().toString());
    }

    public static <T> ApiResponse<T> error(int status, String message, Object details) {
        return new ApiResponse<>(false, null, new ApiError(message, status, details), Instant.now().toString());
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public ApiError getError() { return error; }
    public void setError(ApiError error) { this.error = error; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ApiError {
        private String message;
        private int status;
        private Object details;

        public ApiError(String message, int status) {
            this.message = message;
            this.status = status;
        }

        public ApiError(String message, int status, Object details) {
            this.message = message;
            this.status = status;
            this.details = details;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public int getStatus() { return status; }
        public void setStatus(int status) { this.status = status; }
        public Object getDetails() { return details; }
        public void setDetails(Object details) { this.details = details; }
    }
}
