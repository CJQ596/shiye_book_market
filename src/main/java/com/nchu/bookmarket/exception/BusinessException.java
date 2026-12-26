package com.nchu.bookmarket.exception;

/**
 * 可预期的业务/校验失败，消息可直接展示给用户。
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
