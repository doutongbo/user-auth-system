package com.example.userauth.common;

import java.io.Serializable;

/**
 * 统一响应结果封装
 * @param <T> 数据类型
 */
public class Result<T> implements Serializable {

    private Integer code;      // 状态码：200成功，其他失败
    private String message;    // 提示信息
    private T data;           // 返回数据

    public Result() {}

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    /** 成功 */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /** 成功 - 带数据 */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功 - 带数据和消息 */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /** 失败 */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败 - 自定义状态码 */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}