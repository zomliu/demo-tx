package org.leon.account.transaction.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferResponse {

    private String status; // pending, success, failed
    private String transactionId;
}
