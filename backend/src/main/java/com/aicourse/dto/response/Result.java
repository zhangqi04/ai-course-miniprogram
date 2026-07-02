package com.aicourse.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应包装
 * 对齐前端 request.js：{ code, message, data }
 * code=200 -> resolve(data)
 * code=401 -> handleTokenExpired
 * 其他    -> reject({ code, message })
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private Integer code;
    private String message;
    private T data;

    /** 成功（有数据） */
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功（无数据） */
    public static <T> Result<T> ok() {
        return new Result<>(200, "success", null);
    }

    /** 业务失败 */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    /** 未登录 / Token 失效 -> 前端触发自动重登录 */
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null);
    }
}
