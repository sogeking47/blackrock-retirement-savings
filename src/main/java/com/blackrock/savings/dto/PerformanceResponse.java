package com.blackrock.savings.dto;

public record PerformanceResponse(
        String time,
        String memory,
        int threads
) {}