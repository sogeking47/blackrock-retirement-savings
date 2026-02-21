package com.blackrock.savings.dto;

public record InvalidTransactionResponse(
        TransactionResponse transaction,
        String message
) {}
