package com.flashcampus.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包实体
 */
@Data
@TableName("fc_wallet")
public class Wallet implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 钱包ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 余额 */
    private BigDecimal balance;

    /** 冻结金额 */
    private BigDecimal frozenAmount;

    /** 累计收入 */
    private BigDecimal totalIncome;

    /** 累计支出 */
    private BigDecimal totalExpense;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
