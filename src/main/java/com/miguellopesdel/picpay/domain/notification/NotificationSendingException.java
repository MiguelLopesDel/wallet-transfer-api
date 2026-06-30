package com.miguellopesdel.picpay.domain.notification;

public class NotificationSendingException extends RuntimeException {
    public NotificationSendingException(String string) {
        super(string);
    }
}
