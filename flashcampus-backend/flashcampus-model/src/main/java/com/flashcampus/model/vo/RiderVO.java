package com.flashcampus.model.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手VO
 */
@Data
public class RiderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 骑手ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 手机号 */
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 真实姓名 */
    private String realName;

    /** 学号 */
    private String studentId;

    /** 学校名称 */
    private String schoolName;

    /** 审核状态 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 骑手状态 */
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
    private LocalDateTime createTime;
}
