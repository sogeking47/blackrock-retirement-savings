package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ReturnsRequest(

        @NotNull @Positive Integer age,
        @NotNull @Positive Double wage,
        @NotNull @Positive Double inflation,
        @NotNull List<TransactionResponse> transactions,
        List<PeriodQ> q,
        List<PeriodP> p,
        List<PeriodK> k
) {}