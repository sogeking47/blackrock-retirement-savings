package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ExpenseRequest(

        @NotNull
        LocalDateTime date,

        @NotNull
        @Positive
        Double amount

) {}
