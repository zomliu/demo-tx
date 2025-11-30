package org.leon.account.exception;

public class AccountExistedException extends RuntimeException {
    public AccountExistedException(String message) {
        super(message);
    }
}
