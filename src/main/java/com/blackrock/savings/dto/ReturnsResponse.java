package com.blackrock.savings.dto;

import java.util.List;

public record ReturnsResponse(
        Double transactionsTotalAmount,
        Double transactionsTotalCeiling,
        List<SavingsByDateResponse> savingsByDates
) {}