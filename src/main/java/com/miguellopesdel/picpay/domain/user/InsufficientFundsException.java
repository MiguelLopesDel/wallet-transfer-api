package com.miguellopesdel.picpay.domain.user;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String string) {
        super(string);
    }
}
