package org.leon.account;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.relops.snowflake.Snowflake;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.leon.account.common.HmacUtils;
import org.leon.account.common.PasswordUtil;
import org.leon.account.common.UUIDv7Generator;
import org.leon.account.event.service.EventService;
import org.leon.account.mapper.AccountMapper;
import org.leon.account.mapper.TransactionMapper;
import org.leon.account.model.Account;
import org.leon.account.model.Transaction;
import org.leon.account.model.TransactionStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;

import static com.fasterxml.jackson.databind.jsonFormatVisitors.JsonValueFormat.UUID;

@SpringBootTest
public class MapperTests {

    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private TransactionMapper transactionMapper;

    @Value("${app.login.token.secret:strong}")
    private String tokenSecret;

    @Test
    void testAccountList() {
        accountMapper.selectList(null).forEach(System.out::println);
    }

    @Test
    void testTransactionSave() {
        int node = 1;
        Snowflake s = new Snowflake(node);
        long id = s.next();

        // Step1：UTC 日期 yyyyMMdd
        ZonedDateTime utcDate = Instant.now().atZone(ZoneOffset.UTC);
        String date = utcDate.format(DateTimeFormatter.BASIC_ISO_DATE); // -> yyyyMMdd（UTC）

        System.out.println("data str: " + date);
        // Step2：拼接日期 + 雪花ID
        String combined = date + id;


        /*byte[] uuidV7 = UUIDv7Generator.generateUuidV7Bytes();
        String s1 = UUIDv7Generator.bytesToHex(uuidV7);
        System.out.println("s1 str: " + s1);*/
//        String s1 = "019ad358-38ba-7354-14eb-b8329aca687f";
        String s1 = "019ad470-bd1c-73a0-b814-e773c5075397";

        Transaction transaction = new Transaction();
        transaction.setTransactionId(combined);
        transaction.setBusinessId(UUIDv7Generator.uuidStringToBytes(s1));
        transaction.setFromAccountId(7400752901125050368L);
        transaction.setToAccountId(7400752901125050369L);
        transaction.setAmount(100L);
        transaction.setAfterBalance(900L);
        transaction.setStatus(TransactionStatusEnum.PENDING.getStatus());
        transaction.setInitiatedAt(Instant.now().toEpochMilli());
        transaction.setCreatedAt(Instant.now().toEpochMilli());
        transaction.setFinishedAt(Instant.now().toEpochMilli());

        try {
            transactionMapper.insert(transaction);
        } catch (DuplicateKeyException de) {
            System.out.println("catch error: " + de);
        }
    }

    @Test
    void selectTransaction() {
        String s1 = "019ad358-38ba-7354-14eb-b8329aca687f";
        QueryWrapper<Transaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.allEq(Map.of("business_id", UUIDv7Generator.uuidStringToBytes(s1)));
        Transaction t = transactionMapper.selectOne(queryWrapper);
        System.out.println(t.getTransactionId() + " :: " + t.getStatus());
    }

    @Test
    void testAccountSave() {
        int node = 1;
        Snowflake s = new Snowflake(node);
        long id = s.next();

        Account account = new Account();
        account.setAccountId(id);
        account.setUserId("zzz@gmail.com");
        account.setPasswordHash(PasswordUtil.hashPassword("this-is-password"));
        account.setUserType("email");
        account.setBalance(100L);
        account.setCurrency("CNY");
        account.setCreatedAt(Instant.now().toEpochMilli());
        account.setUpdatedAt(Instant.now().toEpochMilli());
        accountMapper.insert(account);
    }

    @Test
    void testHmac() {
        String payload = "1234567";
        String sign = HmacUtils.sign(payload, tokenSecret);

        boolean verify = HmacUtils.verify(payload, tokenSecret, sign);

        Assertions.assertTrue(verify);
    }

    @Test
    void testUUIDV7() {
        String s1 = "019ad470-bd1c-73a0-b814-e773c5075393";
        byte[] bytes = UUIDv7Generator.uuidStringToBytes(s1);
        System.out.println(Base64.getEncoder().encodeToString(bytes));
    }
}
