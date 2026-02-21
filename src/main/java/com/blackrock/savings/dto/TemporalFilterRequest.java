package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TemporalFilterRequest(

        @NotNull List<TransactionResponse> transactions,
        List<PeriodQ> q,
        List<PeriodP> p,
        List<PeriodK> k

) {}
