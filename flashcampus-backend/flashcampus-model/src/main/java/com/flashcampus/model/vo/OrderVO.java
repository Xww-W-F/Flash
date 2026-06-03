package com.flashcampus.model.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单VO
 */
@Data
public class OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 用户昵称 */
    private String userName;

    /** 骑手ID */
    private Long riderId;

    /** 骑手姓名 */
    private String riderName;

    /** 骑手电话 */
    private String riderPhone;

    /** 配送类型 */
    private Integer deliveryType;

    /** 配送类型名称 */
    private String deliveryTypeName;

    /** 取货地址 */
    private String pickupAddress;

    /** 取货纬度 */
    private BigDecimal pickupLat;

    /** 取货经度 */
    private BigDecimal pickupLng;

    /** 收货地址 */
    private String deliveryAddress;

    /** 收货纬度 */
    private BigDecimal deliveryLat;

    /** 收货经度 */
    private BigDecimal deliveryLng;

    /** 物品描述 */
    private String itemDesc;

    /** 物品重量 */
    private BigDecimal weight;

    /** 备注 */
    private String remark;

    /** 配送费 */
    private BigDecimal deliveryFee;

    /** 订单状态 */
    private Integer status;

    /** 订单状态名称 */
    private String statusName;

    /** 骑手接单时间 */
    private LocalDateTime acceptTime;

    /** 取货时间 */
    private LocalDateTime pickupTime;

    /** 送达时间 */
    private LocalDateTime deliveryTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 预计送达时间 */
    private LocalDateTime eta;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 距离（米） */
    private Double distance;
}
