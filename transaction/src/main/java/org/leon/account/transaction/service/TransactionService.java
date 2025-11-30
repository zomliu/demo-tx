package org.leon.account.transaction.service;

import org.leon.account.exception.InsufficientBalanceException;
import org.leon.account.model.Account;
import org.leon.account.transaction.vo.CreateTransactionRecordResponse;
import org.leon.account.transaction.vo.TransferMoneyResponse;
import org.leon.account.transaction.vo.TransferRequest;

public interface TransactionService {

    /**
     * @return transaction_id
     */
    CreateTransactionRecordResponse tryCreateTransactionRecord(TransferRequest request, Account fromAccount);
    TransferMoneyResponse transferMoney(Long fromAccountId, Long toAccountId, Long amount, String transactionId) throws InsufficientBalanceException, Exception;
    void updateTransactionFailed(String transactionId);
}
