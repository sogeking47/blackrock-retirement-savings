package com.blackrock.savings.dto;

import java.util.List;

public record TemporalFilterResponse(
        Double transactionsTotalAmount,
        Double transactionsTotalCeiling,
        List<SavingsByDateResponse> savingsByDates
) {}