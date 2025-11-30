package org.leon.account.transaction.vo;

import lombok.Getter;
import lombok.Setter;
import org.leon.account.model.Transaction;

@Getter
@Setter
public class CreateTransactionRecordResponse {

    private boolean success = true;
    private boolean isExisted = false;
    private String message;
    private Transaction transaction;

}
