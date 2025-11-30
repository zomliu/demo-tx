package org.leon.account.transaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.relops.snowflake.Snowflake;
import org.leon.account.common.PasswordUtil;
import org.leon.account.exception.AccountExistedException;
import org.leon.account.mapper.AccountMapper;
import org.leon.account.model.Account;
import org.leon.account.transaction.service.AccountService;
import org.leon.account.transaction.vo.LoginResponse;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final Snowflake snowflake;

    private final String CURRENCY_CNY = "CNY";

    public AccountServiceImpl(AccountMapper accountMapper,  Snowflake snowflake) {
        this.accountMapper = accountMapper;
        this.snowflake = snowflake;
    }

    @Override
    public void createAccount(Account account, String password) throws AccountExistedException {
        String passwordHash = PasswordUtil.hashPassword(password);
        account.setAccountId(snowflake.next());
        account.setUserType("email");
        account.setCurrency(CURRENCY_CNY);
        account.setPasswordHash(passwordHash);
        account.setCreatedAt(Instant.now().toEpochMilli());
        account.setUpdatedAt(Instant.now().toEpochMilli());
        try {
            accountMapper.insert(account);
        } catch (DuplicateKeyException e){
            throw new AccountExistedException("existed");
        }
    }

    @Override
    public LoginResponse login(String userId, String password) {
        LoginResponse response = new LoginResponse();
        response.setSuccess(true);

        QueryWrapper<Account> queryWrapper = new QueryWrapper<>();
        queryWrapper.allEq(Map.of("user_id", userId, "currency",  CURRENCY_CNY));
        Account account = accountMapper.selectOne(queryWrapper);
        if (account == null){
            response.setSuccess(false);
            response.setMessage("Account not found");
            return response;
        }
        boolean ok = PasswordUtil.matches(password, account.getPasswordHash());
        if (ok) {
            response.setAccountId(account.getAccountId());
        } else {
            response.setSuccess(false);
            response.setMessage("Wrong password");
        }
        return response;
    }

    @Override
    public Account getAccountByUserId(String userId) {
        QueryWrapper<Account> queryWrapper = new QueryWrapper<>();
        queryWrapper.allEq(Map.of("user_id", userId, "currency",  CURRENCY_CNY));
        return accountMapper.selectOne(queryWrapper);
    }

    @Override
    public Account getAccountByAccountId(Long accountId) {
        return accountMapper.selectById(accountId);
    }
}
