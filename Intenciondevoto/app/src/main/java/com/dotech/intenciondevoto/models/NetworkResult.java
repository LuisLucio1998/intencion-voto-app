package com.dotech.intenciondevoto.models;

import androidx.annotation.NonNull;

import org.jetbrains.annotations.Contract;

public class NetworkResult<T> {
    private final T data;
    private final String error;
    private final int statusCode;

    private NetworkResult(T data, String error, int statusCode) {
        this.data = data;
        this.error = error;
        this.statusCode = statusCode;
    }

    @NonNull
    @Contract(value = "_ -> new", pure = true)
    public static <T> NetworkResult<T> success(T data) {
        return new NetworkResult<>(data, null, 200);
    }

    @NonNull
    @Contract(value = "_, _ -> new", pure = true)
    public static <T> NetworkResult<T> error(String error, int statusCode) {
        return new NetworkResult<>(null, error, statusCode);
    }

    public boolean isSuccess() {
        return error == null;
    }

    public T getData() {
        return data;
    }

    public String getError() {
        return error;
    }

    public int getStatusCode() {
        return statusCode;
    }
}