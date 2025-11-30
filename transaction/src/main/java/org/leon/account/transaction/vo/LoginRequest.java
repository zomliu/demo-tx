package org.leon.account.transaction.vo;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

@Setter
@Getter
public class LoginRequest {

    private String userId;
    private String password;
    private String ticket; // 人机验证


    public boolean validate() {
        return StringUtils.isNotBlank(userId)
                && StringUtils.isNotBlank(password)
                && StringUtils.isNotBlank(ticket);
    }
}
