package org.leon.account.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.leon.account.common.HmacUtils;
import org.leon.account.exception.AccountExistedException;
import org.leon.account.exception.InsufficientBalanceException;
import org.leon.account.model.Account;
import org.leon.account.model.Transaction;
import org.leon.account.model.TransactionStatusEnum;
import org.leon.account.transaction.service.AccountService;
import org.leon.account.transaction.service.TransactionService;
import org.leon.account.transaction.vo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    @Value("${app.login.token.secret:strong}")
    private String tokenSecret;


    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/user/{userId}/check_exist")
    public ResponseEntity<ResponseVo> checkUserIdExists(@PathVariable String userId) {
        Account account = accountService.getAccountByUserId(userId);
        if (account == null) {
            return ResponseEntity.ok(new ResponseVo(-10, "not exist", null));
        }
        return ResponseEntity.ok(new ResponseVo(0, "success", account));
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseVo> login(@RequestBody LoginRequest loginRequest) {
        if (!loginRequest.validate()) {
            log.info("miss parameter when register account");
            return ResponseEntity.ok(new ResponseVo(0, "Invalid Request",null));
        }
        LoginResponse loginResp = accountService.login(loginRequest.getUserId(), loginRequest.getPassword());
        if (!loginResp.isSuccess()) {
            return ResponseEntity.ok(new ResponseVo(0, loginResp.getMessage(), loginResp));
        }

        loginResp.setMessage("success");
        String token = HmacUtils.sign(loginResp.getAccountId()+"", tokenSecret);
        loginResp.setToken(loginResp.getAccountId()+":"+token);
        return ResponseEntity.ok(new ResponseVo(0, "success", loginResp));
    }

    @PostMapping("/register")
    public ResponseEntity<ResponseVo> register(@RequestBody LoginRequest request) {
        if (!request.validate()) {
            log.info("miss parameter when register account");
            return ResponseEntity.ok(new ResponseVo(0, "Invalid Request",null));
        }
        Account account = new Account();
        account.setUserId(request.getUserId());
        try {
            accountService.createAccount(account, request.getPassword());
        } catch (AccountExistedException e){
            return ResponseEntity.ok(new ResponseVo(-1, "User existed", null));
        }

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setSuccess(Boolean.TRUE);
        loginResponse.setMessage("success");
        loginResponse.setAccountId(account.getAccountId());

        String token = HmacUtils.sign(account.getAccountId()+"", tokenSecret);
        loginResponse.setToken(account.getAccountId()+":"+token);
        return ResponseEntity.ok(new ResponseVo(0, "success", loginResponse));
    }

    @GetMapping("/{accountId}/balance")
    public  ResponseEntity<ResponseVo> balance(@PathVariable Long accountId, @RequestHeader("Authorization") String authHeader) {
        log.info("get balance by account id {}", authHeader);
        String loginAccountId = authHeader.replace("Basic ", "").split(":")[0];
        if (!StringUtils.equals(loginAccountId, accountId.toString())) {
            log.info("account id not match login account id");
            return ResponseEntity.ok(new ResponseVo(-1, "Invalid Request", null));
        }
        Account account = accountService.getAccountByAccountId(accountId);
        return ResponseEntity.ok(new ResponseVo(0, "success", Map.of("balance", account.getBalance())));
    }

    @PostMapping("/transfer")
    public ResponseEntity<ResponseVo> transfer(@RequestBody TransferRequest request) {
        if (!request.validate()) {
            log.info("miss parameter when transfer account");
            return ResponseEntity.ok(new ResponseVo(-1, "Invalid Request",null));
        }
        if (!request.validateBusinessId()) {
            log.info("business is is not a valid UUIDv7");
            return ResponseEntity.ok(new ResponseVo(-1, "Invalid business_id",null));
        }

        if (request.getFromAccountId() == request.getToAccountId()) {
            return ResponseEntity.ok(new ResponseVo(-1, "Can not transfer to your self",null));
        }
        Account toAccount = accountService.getAccountByAccountId(request.getToAccountId());
        Account fromAccount = accountService.getAccountByAccountId(request.getFromAccountId());
        if (toAccount == null) {
            log.info("Target account is null");
            return ResponseEntity.ok(new ResponseVo(-1, "Target Account not existed",null));
        }
        if (fromAccount == null) {
            log.info("From account is null");
            return ResponseEntity.ok(new ResponseVo(-1, "From account not existed",null));
        }
        if (fromAccount.getBalance() < request.getAmount()) {
            return ResponseEntity.ok(new ResponseVo(-1, "insufficient balance",null));
        }
        CreateTransactionRecordResponse createTransactionRecordResponse;
        try {
            createTransactionRecordResponse = transactionService.tryCreateTransactionRecord(request, fromAccount);
        } catch (Exception e){
            return ResponseEntity.ok(new ResponseVo(-1, "Failed, Try again later.", null));
        }
        // 插入成功
        if (createTransactionRecordResponse.isSuccess()) {
            Transaction transactionRecord = createTransactionRecordResponse.getTransaction();
            // 如果已存在, 说明是重复请求, 直接返回状态
            if (createTransactionRecordResponse.isExisted()) {
                var tr = new TransferResponse();
                tr.setStatus(transactionRecord.getStatus());
                tr.setTransactionId(transactionRecord.getTransactionId());
                if (transactionRecord.getStatus().equals(TransactionStatusEnum.SUCCESS.getStatus())) {
                    return ResponseEntity.ok(new ResponseVo(0, "Transfer success", tr));
                }
                return ResponseEntity.ok(new ResponseVo(0, "Transfer is processing", tr));
            }
            try {
                // 顺利插入后则进行转账
                transactionService.transferMoney(request.getFromAccountId(), request.getToAccountId(), request.getAmount(), transactionRecord.getTransactionId());
                var tr = new TransferResponse();
                tr.setStatus(TransactionStatusEnum.SUCCESS.getStatus());
                tr.setTransactionId(transactionRecord.getTransactionId());
                return ResponseEntity.ok(new ResponseVo(0, "success", tr));
            } catch (InsufficientBalanceException be) {
                return ResponseEntity.ok(new ResponseVo(-1, be.getMessage(),null));
            } catch (Exception e) {
                transactionService.updateTransactionFailed(transactionRecord.getTransactionId());
                return ResponseEntity.ok(new ResponseVo(-1, "Failed, Try again later.", null));
            }

        } else {
            return ResponseEntity.ok(new ResponseVo(-1, "Failed, Try again later.", null));
        }
    }

}
