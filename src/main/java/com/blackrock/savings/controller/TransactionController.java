package com.blackrock.savings.controller;

import com.blackrock.savings.dto.*;
import com.blackrock.savings.service.TemporalConstraintService;
import com.blackrock.savings.service.TransactionService;
import com.blackrock.savings.service.TransactionValidatorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/blackrock/challenge/v1")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionValidatorService transactionValidatorService;
    private final TemporalConstraintService temporalConstraintService;

    public TransactionController(TransactionService transactionService,
                                 TransactionValidatorService transactionValidatorService,
                                 TemporalConstraintService temporalConstraintService) {
        this.transactionService = transactionService;
        this.transactionValidatorService = transactionValidatorService;
        this.temporalConstraintService = temporalConstraintService;
    }

    @PostMapping("/transactions:parse")
    public List<TransactionResponse> parseTransactions(
            @RequestBody @Valid List<ExpenseRequest> expenses) {

        return transactionService.parseTransactions(expenses);
    }

    @PostMapping("/transactions:validator")
    public TransactionValidatorResponse validateTransactions(
            @RequestBody @Valid TransactionValidatorRequest request) {

        return transactionValidatorService.validate(request);
    }

    @PostMapping("/transactions:filter")
    public TemporalFilterResponse filterTransactions(
            @RequestBody @Valid TemporalFilterRequest request) {

        return temporalConstraintService.applyTemporalRules(request);
    }
}
