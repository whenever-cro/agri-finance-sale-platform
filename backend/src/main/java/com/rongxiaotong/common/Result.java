package com.rongxiaotong.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应体：{@code code / message / data / timestamp}。
 * 与《概要设计说明书》3.3「返回统一包含状态码、提示信息与业务数据」一致。
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMessage(ResultCode.SUCCESS.getMessage());
        r.setData(data);
        return r;
    }

    public static <T> Result<T> fail(ResultCode code) {
        return fail(code, code.getMessage());
    }

    public static <T> Result<T> fail(ResultCode code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code.getCode());
        r.setMessage(message);
        return r;
    }
}
