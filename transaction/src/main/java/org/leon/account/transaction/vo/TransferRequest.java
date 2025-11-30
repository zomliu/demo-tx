package org.leon.account.transaction.vo;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.leon.account.common.UUIDv7Generator;

@Setter
@Getter
public class TransferRequest {

    private long fromAccountId;
    private long toAccountId;
    private long amount;
    private String businessId;

    public boolean validate() {
        return amount > 0 && toAccountId > 0 && fromAccountId > 0;
    }

    public boolean validateBusinessId() {
        if (StringUtils.isBlank(businessId)) {
            return false;
        }
        try {
            UUIDv7Generator.uuidStringToBytes(businessId);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

}
