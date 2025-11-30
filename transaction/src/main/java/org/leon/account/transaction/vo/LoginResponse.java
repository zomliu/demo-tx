package org.leon.account.transaction.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {

    private boolean success;
    private String message;
    private Long accountId;
    private String token;   // 简易 token

}
