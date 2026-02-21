package com.blackrock.savings.controller;

import com.blackrock.savings.dto.*;
import com.blackrock.savings.service.InvestmentService;
import com.blackrock.savings.service.TemporalConstraintService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blackrock/challenge/v1")
public class ReturnsController {

    private final TemporalConstraintService temporalService;
    private final InvestmentService investmentService;

    public ReturnsController(TemporalConstraintService temporalService,
                             InvestmentService investmentService) {
        this.temporalService = temporalService;
        this.investmentService = investmentService;
    }

    @PostMapping("/returns:nps")
    public ReturnsResponse calculateNps(@RequestBody @Valid ReturnsRequest request) {

        TemporalFilterResponse filtered =
                temporalService.applyTemporalRules(
                        new TemporalFilterRequest(
                                request.transactions(),
                                request.q(),
                                request.p(),
                                request.k()
                        )
                );

        List<SavingsByDateResponse> returns =
                investmentService.calculateReturns(
                        filtered.savingsByDates(),
                        request.age(),
                        request.wage(),
                        request.inflation(),
                        0.0711,
                        true
                );

        return new ReturnsResponse(
                filtered.transactionsTotalAmount(),
                filtered.transactionsTotalCeiling(),
                returns
        );
    }

    @PostMapping("/returns:index")
    public ReturnsResponse calculateIndex(@RequestBody @Valid ReturnsRequest request) {

        TemporalFilterResponse filtered =
                temporalService.applyTemporalRules(
                        new TemporalFilterRequest(
                                request.transactions(),
                                request.q(),
                                request.p(),
                                request.k()
                        )
                );

        List<SavingsByDateResponse> returns =
                investmentService.calculateReturns(
                        filtered.savingsByDates(),
                        request.age(),
                        request.wage(),
                        request.inflation(),
                        0.1449,
                        false
                );

        return new ReturnsResponse(
                filtered.transactionsTotalAmount(),
                filtered.transactionsTotalCeiling(),
                returns
        );
    }
}