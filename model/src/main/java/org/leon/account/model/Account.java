package org.leon.account.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 账户表实体
 */
@Data
@Accessors(chain = true)
@TableName("account")
public class Account {

    /**
     * 账户ID，系统内部唯一(雪花ID)
     */
    @TableId(value = "account_id", type = IdType.NONE) // 非自增，业务生成
    private Long accountId;

    /**
     * 用户ID标识
     */
    private String userId;

    /**
     * 密码 BCrypt 哈希
     */
    private String passwordHash;

    /**
     * 若使用 Argon2, PBKDF2 加密必需
     */
    private String passwordSalt;

    /**
     * 用户标识类型: email/phone/google/apple
     */
    private String userType;

    /**
     * 币种（如 CNY、USD）
     */
    private String currency;

    /**
     * 可用余额，单位为最小货币单位（如分）
     */
    private Long balance;

    /**
     * 账户状态：1正常，2冻结，3关闭
     */
    private Integer status;

    /**
     * 创建时间, UTC ms
     */
    private Long createdAt;

    /**
     * 更新时间, UTC ms
     */
    private Long updatedAt;
}