package com.blackrock.savings.dto;

import java.util.List;

public record TransactionValidatorResponse(
        List<TransactionResponse> valid,
        List<InvalidTransactionResponse> invalid
) {
}
