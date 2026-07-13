package edu.fdzcxy.shop.common;

import java.util.HashMap;
import java.util.Map;
/**
 * 统一返回结果类
 */
public class Result<T> {
    private boolean success;
    private String message;
    private T data;

    // 构造方法
    public Result(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // 成功静态方法
    public static <T> Result<T> success(T data) {
        return new Result<>(true, "操作成功", data);
    }

    public static <T> Result<T> success(T data, String message) {
        return new Result<>(true, message, data);
    }

    // 错误静态方法
    public static <T> Result<T> error(String message) {
        return new Result<>(false, message, null);
    }

    // getter 和 setter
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

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}