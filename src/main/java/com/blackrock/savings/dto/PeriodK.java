package com.blackrock.savings.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record PeriodK(
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end
) {}
