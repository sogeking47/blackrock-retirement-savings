package com.blackrock.savings.dto;

import java.time.LocalDateTime;

public record TransactionResponse(
        LocalDateTime date,
        Double amount,
        Double ceiling,
        Double remanent
) {}
