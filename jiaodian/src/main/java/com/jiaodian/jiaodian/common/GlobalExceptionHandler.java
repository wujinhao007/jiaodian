package com.jiaodian.jiaodian.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 将控制器和服务层抛出的异常统一转换为 HTTP 响应。 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 将请求 DTO 校验失败转换为 400，并返回第一条字段错误信息。
     *
     * @param e 请求参数校验异常
     * @return HTTP 400 和首条校验错误
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<?>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.status(400).body(Result.error(400, message));
    }

    /**
     * 处理未被更具体处理器接管的异常，记录堆栈并返回通用 500 响应。
     *
     * @param e 请求处理中发生的异常
     * @return HTTP 500 和统一格式的错误结果
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handle(Exception e) {
        log.error("处理请求时发生未预期异常", e);
        return ResponseEntity.status(500).body(Result.error(500,"服务器内部错误"));
    }

    /**
     * 将业务异常转换为对应状态码和业务消息；由 Service 校验失败时触发。
     *
     * @param e 携带业务错误码和消息的异常
     * @return 使用异常业务码构造的 HTTP 响应
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<?>> handleBusiness(BusinessException e) {
        return ResponseEntity.status(e.getCode()).body(Result.error(e.getCode(),e.getMessage()));
    }
}
