package com.bikeshare.station.model;

public class ApiResponse<T> {
    private boolean success;
    private String  message;
    private T       data;
    private int     statusCode;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", data, 200);
    }
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, 200);
    }
    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(true, "Creado exitosamente", data, 201);
    }
    public static <T> ApiResponse<T> error(String message, int code) {
        return new ApiResponse<>(false, message, null, code);
    }

    private ApiResponse(boolean success, String message, T data, int statusCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.statusCode = statusCode;
    }

    public boolean isSuccess()  { return success; }
    public String getMessage()  { return message; }
    public T getData()          { return data; }
    public int getStatusCode()  { return statusCode; }
}