package org.leon.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.leon.account.model.Account;

public interface AccountMapper extends BaseMapper<Account> {

    /**
     * 按 account_id 查询并加行锁（悲观锁）
     */
    @Select("SELECT * FROM account WHERE account_id = #{accountId} FOR UPDATE")
    Account selectForUpdate(@Param("accountId") Long accountId);
}
