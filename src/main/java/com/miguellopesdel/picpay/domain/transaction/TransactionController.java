package com.miguellopesdel.picpay.domain.transaction;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@AllArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping({"/transfer", "/transaction"})
    public ResponseEntity<Transaction> createTransaction(@RequestBody @Valid TransactionDTO transactionDTO) {
        return new ResponseEntity<>(transactionService.create(transactionDTO), HttpStatus.CREATED);
    }
}
