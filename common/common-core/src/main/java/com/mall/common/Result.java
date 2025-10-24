package com.mall.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {
    private int code;
    private String message;
    private T result;

    public Result(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Result(String message, T result) {
        this.message = message;
        this.result = result;
    }

    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS, "success");
    }

    public static <T> Result<T> success(T result) {
        return new Result<>(ResultCode.SUCCESS, "success", result);
    }

    public static <T> Result<T> success(String message) {
        return new Result<>(ResultCode.SUCCESS, message);
    }

    public static <T> Result<T> success(String message, T result) {
        return new Result<>(ResultCode.SUCCESS, message, result);
    }

    public static <T> Result<T> error() {
        return new Result<>(ResultCode.ERROR, "error");
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(ResultCode.ERROR, message);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message);
    }

    public static <T> Result<T> error(int code, String message,T result) {
        return new Result<>(code, message, result);
    }
}
