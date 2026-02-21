package com.blackrock.savings.dto;

import java.time.LocalDateTime;

public record SavingsByDateResponse(
        LocalDateTime start,
        LocalDateTime end,
        Double amount,
        Double profit,
        Double taxBenefit
) {}
