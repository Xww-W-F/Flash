package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评价实体
 */
@Data
@TableName("fc_evaluation")
public class Evaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 评价ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 用户ID */
    private Long userId;

    /** 骑手ID */
    private Long riderId;

    /** 评分：1-5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 标签（JSON数组） */
    private String tags;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
