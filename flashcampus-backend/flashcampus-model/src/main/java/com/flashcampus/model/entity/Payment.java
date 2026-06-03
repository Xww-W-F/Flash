package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体
 */
@Data
@TableName("fc_payment")
public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 支付ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 支付流水号 */
    private String payNo;

    /** 订单ID */
    private Long orderId;

    /** 用户ID */
    private Long userId;

    /** 支付金额 */
    private BigDecimal amount;

    /** 支付方式：1-余额，2-微信，3-支付宝 */
    private Integer payMethod;

    /** 支付状态：0-待支付，1-已支付，2-已退款 */
    private Integer status;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 退款时间 */
    private LocalDateTime refundTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
