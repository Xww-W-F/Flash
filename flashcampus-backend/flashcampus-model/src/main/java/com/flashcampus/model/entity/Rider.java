package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手实体
 */
@Data
@TableName("fc_rider")
public class Rider implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 骑手ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 真实姓名 */
    private String realName;

    /** 身份证号 */
    private String idCard;

    /** 学号 */
    private String studentId;

    /** 学校名称 */
    private String schoolName;

    /** 审核状态：0-待审核，1-通过，2-拒绝 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 骑手状态：0-离线，1-在线，2-配送中 */
    private Integer status;

    /** 当前纬度 */
    private BigDecimal currentLat;

    /** 当前经度 */
    private BigDecimal currentLng;

    /** 评分 */
    private BigDecimal rating;

    /** 总接单数 */
    private Integer totalOrders;

    /** 今日接单数 */
    private Integer todayOrders;

    /** 总收入 */
    private BigDecimal totalIncome;

    /** 今日收入 */
    private BigDecimal todayIncome;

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
