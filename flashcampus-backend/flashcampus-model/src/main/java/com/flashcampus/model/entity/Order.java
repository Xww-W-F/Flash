package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("fc_order")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 骑手ID */
    private Long riderId;

    /** 配送类型：1-外卖，2-快递，3-文件，4-物品 */
    private Integer deliveryType;

    /** 取货地址 */
    private String pickupAddress;

    /** 取货纬度 */
    private BigDecimal pickupLat;

    /** 取货经度 */
    private BigDecimal pickupLng;

    /** 取货联系人 */
    private String pickupContact;

    /** 取货联系电话 */
    private String pickupPhone;

    /** 收货地址 */
    private String deliveryAddress;

    /** 收货纬度 */
    private BigDecimal deliveryLat;

    /** 收货经度 */
    private BigDecimal deliveryLng;

    /** 收货联系人 */
    private String deliveryContact;

    /** 收货联系电话 */
    private String deliveryPhone;

    /** 物品描述 */
    private String itemDesc;

    /** 物品重量（kg） */
    private BigDecimal weight;

    /** 备注 */
    private String remark;

    /** 配送费 */
    private BigDecimal deliveryFee;

    /** 实际支付金额 */
    private BigDecimal actualAmount;

    /** 订单状态：0-待支付，1-待接单，2-已接单，3-取货中，4-配送中，5-已送达，6-已完成，7-已取消，8-已退款 */
    private Integer status;

    /** 骑手接单时间 */
    private LocalDateTime acceptTime;

    /** 取货时间 */
    private LocalDateTime pickupTime;

    /** 送达时间 */
    private LocalDateTime deliveryTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 取消原因 */
    private String cancelReason;

    /** 预计送达时间 */
    private LocalDateTime eta;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
