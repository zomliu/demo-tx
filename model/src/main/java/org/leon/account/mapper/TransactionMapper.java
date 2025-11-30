package org.leon.account.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.leon.account.model.Transaction;

public interface TransactionMapper extends BaseMapper<Transaction> {

    @Update("""
        UPDATE transaction
        SET status = #{toStatus}, after_balance = #{afterBalance}, finished_at = #{finishAt}
        WHERE transaction_id = #{txId} AND status = #{fromStatus}
        """)
    int updateFinishStatus(
            @Param("txId") String txId,
            @Param("fromStatus") String fromStatus,
            @Param("toStatus") String toStatus,
            @Param("afterBalance") long afterBalance,
            @Param("finishAt") long finishAt);

    @Update("""
        UPDATE transaction
        SET status = #{toStatus}, finished_at = #{finishAt}
        WHERE transaction_id = #{txId} AND status = #{fromStatus}
        """)
    int updateFailedStatus(@Param("txId") String txId, @Param("fromStatus") String fromStatus, @Param("toStatus") String toStatus, @Param("finishAt") long finishAt);
}
