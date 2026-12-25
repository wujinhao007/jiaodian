package com.jiaodian.jiaodian.common;

import lombok.Data;

/**
 * 前后端接口统一响应结构，data 类型由具体接口决定。
 *
 * @param <T> 响应数据类型
 */
@Data
public class Result<T> {
    /** 所有成功响应使用的统一状态码。 */
    private  static final Integer SUCCESS_CODE = 200;
    /** 接口状态码；成功为 200，错误时使用业务异常对应的码。 */
    private Integer code;
    /** 面向前端的结果说明。 */
    private String message;
    /** 接口实际返回的数据；错误结果通常为 null。 */
    private T data;

    /**
     * 创建成功响应；由 Controller 包装 Service 返回的数据。
     *
     * @param data 成功时返回的业务数据
     * @param <T> 数据类型
     * @return code 为 200、message 为 success 的响应对象
     */
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(SUCCESS_CODE);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    /**
     * 创建错误响应，供全局异常处理器返回。
     *
     * @param code 错误码
     * @param message 面向调用方的错误说明
     * @param <T> 响应数据类型；错误结果不包含 data
     * @return 填入错误码和消息的响应对象
     */
    public static <T> Result<T> error(Integer code,String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}