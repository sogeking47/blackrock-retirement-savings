package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

public record PeriodP(
        @NotNull @PositiveOrZero Double extra,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end
) {}
