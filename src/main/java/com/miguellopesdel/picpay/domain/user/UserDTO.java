package com.miguellopesdel.picpay.domain.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record UserDTO(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String document,
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotNull @PositiveOrZero BigDecimal balance,
        @NotNull UserType userType
) {
}
