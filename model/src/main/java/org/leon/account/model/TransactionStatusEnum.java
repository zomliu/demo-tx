package org.leon.account.model;

public enum TransactionStatusEnum {

    PENDING("pending"),
    SUCCESS("success"),
    FAILED("failed");

    private String status;
    TransactionStatusEnum(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
