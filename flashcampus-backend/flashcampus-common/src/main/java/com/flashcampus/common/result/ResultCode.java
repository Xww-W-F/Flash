package com.flashcampus.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {
    
    /** 成功 */
    SUCCESS(200, "操作成功"),
    
    /** 失败 */
    FAIL(500, "操作失败"),
    
    /** 参数错误 */
    PARAM_ERROR(400, "参数错误"),
    
    /** 未授权 */
    UNAUTHORIZED(401, "未登录或登录已过期"),
    
    /** 禁止访问 */
    FORBIDDEN(403, "没有相关权限"),
    
    /** 资源不存在 */
    NOT_FOUND(404, "资源不存在"),
    
    /** 服务器内部错误 */
    SERVER_ERROR(500, "服务器内部错误"),
    
    /** 业务错误 */
    BUSINESS_ERROR(600, "业务异常"),
    
    // ========== 用户相关 ==========
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_EXISTS(1004, "用户已存在"),
    VERIFY_CODE_ERROR(1005, "验证码错误"),
    VERIFY_CODE_EXPIRED(1006, "验证码已过期"),
    
    // ========== 订单相关 ==========
    ORDER_NOT_FOUND(2001, "订单不存在"),
    ORDER_STATUS_ERROR(2002, "订单状态异常"),
    ORDER_CANCEL_FAILED(2003, "订单取消失败"),
    ORDER_ALREADY_PAID(2004, "订单已支付"),
    
    // ========== 骑手相关 ==========
    RIDER_NOT_FOUND(3001, "骑手不存在"),
    RIDER_NOT_VERIFIED(3002, "骑手未认证"),
    RIDER_ORDER_LIMIT(3003, "骑手接单数已达上限"),
    RIDER_ALREADY_EXISTS(3004, "骑手信息已存在"),
    
    // ========== 商家相关 ==========
    MERCHANT_NOT_FOUND(4001, "商家不存在"),
    MERCHANT_NOT_VERIFIED(4002, "商家未认证"),
    MERCHANT_ALREADY_EXISTS(4003, "商家信息已存在"),
    
    // ========== 支付相关 ==========
    PAY_ORDER_NOT_FOUND(5001, "支付订单不存在"),
    PAY_AMOUNT_ERROR(5002, "支付金额错误"),
    PAY_BALANCE_NOT_ENOUGH(5003, "余额不足"),
    PAY_ORDER_EXPIRED(5004, "支付订单已过期"),
    
    // ========== 系统相关 ==========
    SYSTEM_ERROR(9001, "系统异常"),
    SERVICE_UNAVAILABLE(9002, "服务不可用"),
    RATE_LIMIT_EXCEEDED(9003, "请求频率超限");
    
    /** 状态码 */
    private final int code;
    
    /** 消息 */
    private final String msg;
}
