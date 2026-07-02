package com.aicourse.common.exception;

import lombok.Getter;

/**
 * 业务异常
 * 抛出后由 GlobalExceptionHandler 统一捕获并转换为 Result 响应
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
