package com.miguellopesdel.picpay.exception;

import com.miguellopesdel.picpay.domain.notification.NotificationSendingException;
import com.miguellopesdel.picpay.domain.transaction.TransactionNotAuthorizeException;
import com.miguellopesdel.picpay.domain.user.InsufficientFundsException;
import com.miguellopesdel.picpay.domain.user.MerchantTransactionException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class HandlerException {
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ExceptionDTO> duplicateEntry(DataIntegrityViolationException e) {
        return ResponseEntity.badRequest().body(new ExceptionDTO("user is already registered", "400"));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Void> entityNotFound(EntityNotFoundException e) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ExceptionDTO> insufficientMoney(InsufficientFundsException e) {
        return ResponseEntity.badRequest().body(new ExceptionDTO(e.getMessage(), "400"));
    }

    @ExceptionHandler(MerchantTransactionException.class)
    public ResponseEntity<ExceptionDTO> merchantAttemptedTransaction(MerchantTransactionException e) {
        return ResponseEntity.badRequest().body(new ExceptionDTO(e.getMessage(), "400"));
    }

    @ExceptionHandler(NotificationSendingException.class)
    public ResponseEntity<ExceptionDTO> failSendingNotification(NotificationSendingException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ExceptionDTO(e.getMessage(), "502"));
    }

    @ExceptionHandler(TransactionNotAuthorizeException.class)
    public ResponseEntity<ExceptionDTO> failTransaction(TransactionNotAuthorizeException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ExceptionDTO(e.getMessage(), "403"));
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ExceptionDTO> invalidRequest(Exception e) {
        return ResponseEntity.badRequest().body(new ExceptionDTO("invalid request", "400"));
    }
}
