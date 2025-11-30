package org.leon.account.transaction.service;

import org.leon.account.exception.AccountExistedException;
import org.leon.account.model.Account;
import org.leon.account.transaction.vo.LoginResponse;

public interface AccountService {

    void  createAccount(Account account, String password) throws AccountExistedException;
    LoginResponse login(String userId, String password);
    Account getAccountByUserId(String userId);
    Account getAccountByAccountId(Long accountId);
}
