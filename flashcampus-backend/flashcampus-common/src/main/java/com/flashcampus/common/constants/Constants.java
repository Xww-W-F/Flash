package com.flashcampus.common.constants;

/**
 * 系统常量
 */
public class Constants {

    private Constants() {}

    // ========== 用户角色 ==========
    /** 学生 */
    public static final String ROLE_STUDENT = "STUDENT";
    /** 骑手 */
    public static final String ROLE_RIDER = "RIDER";
    /** 商家 */
    public static final String ROLE_MERCHANT = "MERCHANT";
    /** 管理员 */
    public static final String ROLE_ADMIN = "ADMIN";

    // ========== 用户状态 ==========
    /** 正常 */
    public static final int USER_STATUS_NORMAL = 1;
    /** 禁用 */
    public static final int USER_STATUS_DISABLED = 0;

    // ========== 订单状态 ==========
    /** 待支付 */
    public static final int ORDER_STATUS_UNPAID = 0;
    /** 待接单 */
    public static final int ORDER_STATUS_PENDING = 1;
    /** 已接单 */
    public static final int ORDER_STATUS_ACCEPTED = 2;
    /** 取货中 */
    public static final int ORDER_STATUS_PICKING = 3;
    /** 配送中 */
    public static final int ORDER_STATUS_DELIVERING = 4;
    /** 已送达 */
    public static final int ORDER_STATUS_DELIVERED = 5;
    /** 已完成 */
    public static final int ORDER_STATUS_COMPLETED = 6;
    /** 已取消 */
    public static final int ORDER_STATUS_CANCELLED = 7;
    /** 已退款 */
    public static final int ORDER_STATUS_REFUNDED = 8;

    // ========== 配送类型 ==========
    /** 外卖配送 */
    public static final int DELIVERY_TYPE_FOOD = 1;
    /** 快递代取 */
    public static final int DELIVERY_TYPE_EXPRESS = 2;
    /** 文件送达 */
    public static final int DELIVERY_TYPE_DOCUMENT = 3;
    /** 物品配送 */
    public static final int DELIVERY_TYPE_ITEM = 4;

    // ========== 支付状态 ==========
    /** 待支付 */
    public static final int PAY_STATUS_UNPAID = 0;
    /** 已支付 */
    public static final int PAY_STATUS_PAID = 1;
    /** 已退款 */
    public static final int PAY_STATUS_REFUNDED = 2;

    // ========== 骑手状态 ==========
    /** 离线 */
    public static final int RIDER_STATUS_OFFLINE = 0;
    /** 在线 */
    public static final int RIDER_STATUS_ONLINE = 1;
    /** 配送中 */
    public static final int RIDER_STATUS_DELIVERING = 2;

    // ========== 骑手审核状态 ==========
    /** 待审核 */
    public static final int AUDIT_STATUS_PENDING = 0;
    /** 审核通过 */
    public static final int AUDIT_STATUS_APPROVED = 1;
    /** 审核拒绝 */
    public static final int AUDIT_STATUS_REJECTED = 2;

    // ========== 配送费规则 ==========
    /** 基础配送费 */
    public static final double BASE_DELIVERY_FEE = 3.0;
    /** 基础配送距离（公里） */
    public static final double BASE_DISTANCE = 2.0;
    /** 超出距离单价（元/公里） */
    public static final double PER_KM_FEE = 1.0;
    /** 免重量费阈值（kg） */
    public static final double FREE_WEIGHT = 5.0;
    /** 超重单价（元/kg） */
    public static final double PER_KG_FEE = 0.5;
    /** 高峰时段加价 */
    public static final double PEAK_FEE = 1.0;

    // ========== 接单限制 ==========
    /** 骑手最大同时接单数 */
    public static final int MAX_CONCURRENT_ORDERS = 3;
    /** 接单范围（公里） */
    public static final double ORDER_RANGE_KM = 5.0;

    // ========== 超时时间 ==========
    /** 订单超时未接单自动取消时间（毫秒） */
    public static final long ORDER_TIMEOUT = 5 * 60 * 1000L;

    // ========== Redis Key ==========
    /** 用户Token前缀 */
    public static final String REDIS_TOKEN_PREFIX = "token:";
    /** 验证码前缀 */
    public static final String REDIS_CODE_PREFIX = "code:";
    /** 骑手位置Key */
    public static final String REDIS_RIDER_LOCATION = "rider:location";
    /** 骑手状态前缀 */
    public static final String REDIS_RIDER_STATUS_PREFIX = "rider:status:";
    /** 系统配置前缀 */
    public static final String REDIS_CONFIG_PREFIX = "config:";
    /** 接口限流前缀 */
    public static final String REDIS_RATE_LIMIT_PREFIX = "rate_limit:";

    // ========== Token相关 ==========
    /** HTTP请求头 */
    public static final String TOKEN_HEADER = "Authorization";
    /** Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";
}
