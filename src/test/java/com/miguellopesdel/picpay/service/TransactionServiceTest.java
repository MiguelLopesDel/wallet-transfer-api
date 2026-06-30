package com.miguellopesdel.picpay.service;

import com.miguellopesdel.picpay.domain.authorization.AuthorizationService;
import com.miguellopesdel.picpay.domain.notification.NotificationService;
import com.miguellopesdel.picpay.domain.transaction.*;
import com.miguellopesdel.picpay.domain.user.User;
import com.miguellopesdel.picpay.domain.user.UserService;
import com.miguellopesdel.picpay.domain.user.UserType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    @Mock
    private UserService userService;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private AuthorizationService authorizationService;
    @Mock
    private NotificationService notificationService;
    @Autowired
    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void inicializate() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("should create transaction when everything is ok")
    void createTransactionCase1() {
        User sender = new User(1L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.COMMON);
        User receiver = new User(2L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.MERCHANT);
        when(userService.getUserById(1L)).thenReturn(sender);
        when(userService.getUserById(2L)).thenReturn(receiver);
        doNothing().when(authorizationService).authorizeTransaction();
        TransactionDTO transactionDTO = new TransactionDTO(BigDecimal.TEN, 1L, 2L);
        Transaction transaction = transactionService.create(transactionDTO);
        verify(transactionRepository, times(1)).save(any());
        sender.setBalance(BigDecimal.ZERO);
        verify(userService, times(1)).saveUser(sender);
        receiver.setBalance(BigDecimal.valueOf(20));
        verify(userService, times(1)).saveUser(receiver);
        verify(notificationService, times(1)).notify(transaction);
    }

    @Test
    @DisplayName("should throw TransactionNotAuthorizeException when transaction not authorized")
    void createTransactionCase2() {
        User sender = new User(1L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.COMMON);
        User receiver = new User(2L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.MERCHANT);
        when(userService.getUserById(1L)).thenReturn(sender);
        when(userService.getUserById(2L)).thenReturn(receiver);
        doThrow(new TransactionNotAuthorizeException("Transaction not authorized")).when(authorizationService).authorizeTransaction();
        Exception thrown = Assertions.assertThrows(TransactionNotAuthorizeException.class, () -> {
            TransactionDTO transactionDTO = new TransactionDTO(BigDecimal.TEN, 1L, 2L);
            transactionService.create(transactionDTO);
        });

        Assertions.assertEquals("Transaction not authorized", thrown.getMessage());
    }

    @Test
    @DisplayName("should not allow merchant to send money")
    void createTransactionCase3() {
        User sender = new User(1L, "Shop", "Owner", "32434343", "shop@example.com", "senha123", BigDecimal.TEN, UserType.MERCHANT);
        User receiver = new User(2L, "test", "Silva", "32434344", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.COMMON);
        when(userService.getUserById(1L)).thenReturn(sender);
        when(userService.getUserById(2L)).thenReturn(receiver);

        TransactionDTO transactionDTO = new TransactionDTO(BigDecimal.ONE, 1L, 2L);

        assertThatThrownBy(() -> transactionService.create(transactionDTO))
                .hasMessage("Merchant type user cannot carry out transactions");
        verifyNoInteractions(authorizationService, notificationService, transactionRepository);
    }

    @Test
    @DisplayName("should not allow transfer without enough balance")
    void createTransactionCase4() {
        User sender = new User(1L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.ONE, UserType.COMMON);
        User receiver = new User(2L, "Shop", "Owner", "32434344", "shop@example.com", "senha123", BigDecimal.TEN, UserType.MERCHANT);
        when(userService.getUserById(1L)).thenReturn(sender);
        when(userService.getUserById(2L)).thenReturn(receiver);

        TransactionDTO transactionDTO = new TransactionDTO(BigDecimal.TEN, 1L, 2L);

        assertThatThrownBy(() -> transactionService.create(transactionDTO))
                .hasMessage("User does not have the balance to carry out this transaction");
        verifyNoInteractions(authorizationService, notificationService, transactionRepository);
    }

    @Test
    @DisplayName("should not allow payer and payee to be the same user")
    void createTransactionCase5() {
        User user = new User(1L, "test", "Silva", "32434343", "Elenaa@example.com", "senha123", BigDecimal.TEN, UserType.COMMON);
        when(userService.getUserById(1L)).thenReturn(user);

        TransactionDTO transactionDTO = new TransactionDTO(BigDecimal.ONE, 1L, 1L);

        assertThatThrownBy(() -> transactionService.create(transactionDTO))
                .hasMessage("Sender and receiver cannot be the same");
        verifyNoInteractions(authorizationService, notificationService, transactionRepository);
    }
}
