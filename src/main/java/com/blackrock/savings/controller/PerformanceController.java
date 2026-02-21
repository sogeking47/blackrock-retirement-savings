package com.blackrock.savings.controller;

import com.blackrock.savings.dto.PerformanceResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

@RestController
@RequestMapping("/blackrock/challenge/v1")
public class PerformanceController {

    private final long startTime = System.currentTimeMillis();

    @GetMapping("/performance")
    public PerformanceResponse getPerformance() {

        long uptimeMillis = System.currentTimeMillis() - startTime;

        long memoryBytes = Runtime.getRuntime().totalMemory()
                - Runtime.getRuntime().freeMemory();

        double memoryMB = memoryBytes / (1024.0 * 1024.0);

        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        int threadCount = threadBean.getThreadCount();

        return new PerformanceResponse(
                uptimeMillis + " ms",
                String.format("%.2f MB", memoryMB),
                threadCount
        );
    }
}