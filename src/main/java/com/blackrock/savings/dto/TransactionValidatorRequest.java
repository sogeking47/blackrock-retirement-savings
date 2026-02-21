package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record TransactionValidatorRequest(
        @NotNull
        @Positive
        Double wage,

        @NotNull
        List<TransactionResponse> transactions
) {}
