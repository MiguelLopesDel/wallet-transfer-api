package com.miguellopesdel.picpay.domain.transaction;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionDTO(
        @JsonAlias("amount") @NotNull @Positive BigDecimal value,
        @JsonAlias("senderId") @NotNull Long payer,
        @JsonAlias("receiverId") @NotNull Long payee
) {
}
