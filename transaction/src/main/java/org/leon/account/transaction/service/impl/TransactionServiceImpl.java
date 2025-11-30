package org.leon.account.transaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.relops.snowflake.Snowflake;
import lombok.extern.slf4j.Slf4j;
import org.leon.account.common.UUIDv7Generator;
import org.leon.account.exception.InsufficientBalanceException;
import org.leon.account.mapper.AccountMapper;
import org.leon.account.mapper.TransactionMapper;
import org.leon.account.model.Account;
import org.leon.account.model.Transaction;
import org.leon.account.model.TransactionStatusEnum;
import org.leon.account.transaction.service.AccountService;
import org.leon.account.transaction.service.TransactionService;
import org.leon.account.transaction.vo.CreateTransactionRecordResponse;
import org.leon.account.transaction.vo.TransferMoneyResponse;
import org.leon.account.transaction.vo.TransferRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionMapper transactionMapper;
    private final AccountMapper accountMapper;
    private final Snowflake snowflake;

    public TransactionServiceImpl(TransactionMapper transactionMapper, AccountMapper accountMapper, Snowflake snowflake) {
        this.transactionMapper = transactionMapper;
        this.accountMapper = accountMapper;
        this.snowflake = snowflake;
    }

    @Override
    public CreateTransactionRecordResponse tryCreateTransactionRecord(TransferRequest request, Account fromAccount) {
        CreateTransactionRecordResponse response = new CreateTransactionRecordResponse();
        response.setExisted(false);
        ZonedDateTime utcDate = Instant.now().atZone(ZoneOffset.UTC);
        String date = utcDate.format(DateTimeFormatter.BASIC_ISO_DATE); // -> yyyyMMdd（UTC）
        String transactionId = date + snowflake.next();

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setBusinessId(UUIDv7Generator.uuidStringToBytes(request.getBusinessId()));
        transaction.setFromAccountId(fromAccount.getAccountId());
        transaction.setToAccountId(request.getToAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setAfterBalance(fromAccount.getBalance());  // 后续转账操作事务中, 需要更新覆盖这个值
        transaction.setStatus(TransactionStatusEnum.PENDING.getStatus());
        transaction.setInitiatedAt(Instant.now().toEpochMilli());
        transaction.setCreatedAt(Instant.now().toEpochMilli());

        try {
            transactionMapper.insert(transaction);
            response.setTransaction(transaction);
        } catch (DuplicateKeyException de) {
            response.setSuccess(true);
            response.setExisted(true);
            QueryWrapper<Transaction> queryWrapper = new QueryWrapper<>();
            queryWrapper.allEq(Map.of("business_id", UUIDv7Generator.uuidStringToBytes(request.getBusinessId())));
            Transaction t = transactionMapper.selectOne(queryWrapper);
            response.setTransaction(t);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            response.setSuccess(false);
            response.setMessage("server error");
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransferMoneyResponse transferMoney(Long fromAccountId, Long toAccountId, Long amount, String transactionId) throws InsufficientBalanceException, Exception {
        TransferMoneyResponse response = new TransferMoneyResponse();
        response.setSuccess(false);

        Long firstId = fromAccountId < toAccountId ? fromAccountId : toAccountId;
        Long secondId = fromAccountId < toAccountId ? toAccountId : fromAccountId;

        Account firstAccount = accountMapper.selectForUpdate(firstId);
        Account secondAccount = accountMapper.selectForUpdate(secondId);

        // 根据原始 ID 重新映射回 from/to
        Account fromAccount = fromAccountId.equals(firstId) ? firstAccount : secondAccount;
        Account toAccount = toAccountId.equals(firstId) ? firstAccount : secondAccount;

        // 检查转出账户余额
        if (fromAccount.getBalance() < amount) {
            response.setSuccess(false);
            response.setMessage("insufficient balance");
            throw new InsufficientBalanceException("insufficient balance");
        }

        // 执行余额变更
        long afterBalance = fromAccount.getBalance() - amount;
        fromAccount.setBalance(afterBalance);
        toAccount.setBalance(toAccount.getBalance() + amount);

        // 更新数据库
        accountMapper.updateById(fromAccount);
        accountMapper.updateById(toAccount);

        // 更新流水记录
        int affectRows = transactionMapper.updateFinishStatus(
                transactionId,
                TransactionStatusEnum.PENDING.getStatus(),
                TransactionStatusEnum.SUCCESS.getStatus(),
                afterBalance, Instant.now().toEpochMilli()
        );
        if  (affectRows == 0) {
            log.warn("update transaction record failed");
            response.setSuccess(false);
            throw new Exception("update transaction record failed");
        }
        response.setSuccess(true);
        return response;
    }

    public void updateTransactionFailed(String transactionId) {
        transactionMapper.updateFailedStatus(
                transactionId,
                TransactionStatusEnum.PENDING.getStatus(),
                TransactionStatusEnum.FAILED.getStatus(),
                Instant.now().toEpochMilli());
    }
}
