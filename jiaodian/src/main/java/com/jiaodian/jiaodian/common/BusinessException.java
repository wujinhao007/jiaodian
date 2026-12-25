package com.jiaodian.jiaodian.common;

/**
 * 业务层主动拒绝请求时使用的异常，携带可映射为 HTTP 状态的业务代码和提示信息。
 */
public class BusinessException extends RuntimeException {
    private Integer code;

    /**
     * 创建业务异常；由 Service 在权限、输入或数据检查失败时抛出。
     *
     * @param code 业务错误码，通常对应 HTTP 状态码
     * @param message 返回给调用方的错误说明
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 获取异常携带的业务码，供全局异常处理器构造响应。
     *
     * @return 业务错误码
     */
    public Integer getCode() {
        return this.code;
    }
}
