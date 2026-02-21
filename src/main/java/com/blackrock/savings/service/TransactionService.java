package com.blackrock.savings.service;

import com.blackrock.savings.dto.ExpenseRequest;
import com.blackrock.savings.dto.TransactionResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    public List<TransactionResponse> parseTransactions(List<ExpenseRequest> expenses) {

        return expenses.stream()
                .map(expense -> {

                    double ceiling = Math.ceil(expense.amount() / 100.0) * 100;
                    double remanent = ceiling - expense.amount();

                    return new TransactionResponse(
                            expense.date(),
                            expense.amount(),
                            ceiling,
                            remanent
                    );
                })
                .toList();
    }
}