package org.leon.account.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 交易流水表实体
 */
@Data
@Accessors(chain = true)
@TableName("transaction")
public class Transaction {

    /**
     * 流水号（yyyyMMdd+雪花ID）
     */
    @TableId(value = "transaction_id", type = IdType.NONE)
    private String transactionId;

    /**
     * 幂等键（VARBINARY(16) → byte[]）
     */
    private byte[] businessId;

    /**
     * 转出方账户ID
     */
    private Long fromAccountId;

    /**
     * 转入方账户ID
     */
    private Long toAccountId;

    /**
     * 金额, 单位为最小货币单位（如分）
     */
    private Long amount;

    /**
     * 状态 - pending, success, failed
     */
    private String status;

    /**
     * 操作后余额
     */
    private Long afterBalance;

    /**
     * 用户发起转账时间(UTC 毫秒时间戳)
     */
    private Long initiatedAt;

    /**
     * 记录入库时间(UTC 毫秒时间戳)
     */
    private Long createdAt;

    /**
     * 交易完成时间(UTC 毫秒时间戳)
     */
    private Long finishedAt;
}