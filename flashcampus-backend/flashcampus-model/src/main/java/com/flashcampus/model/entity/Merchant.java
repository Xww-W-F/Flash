package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商家实体
 */
@Data
@TableName("fc_merchant")
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商家ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 店铺名称 */
    private String shopName;

    /** 店铺地址 */
    private String shopAddress;

    /** 纬度 */
    private BigDecimal lat;

    /** 经度 */
    private BigDecimal lng;

    /** 联系电话 */
    private String phone;

    /** 营业时间 */
    private String businessHours;

    /** 营业执照URL */
    private String businessLicense;

    /** 食品经营许可证URL */
    private String foodLicense;

    /** 审核状态：0-待审核，1-通过，2-拒绝 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 评分 */
    private BigDecimal rating;

    /** 月销量 */
    private Integer monthlySales;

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
