package com.blackrock.savings.service;

import com.blackrock.savings.dto.InvalidTransactionResponse;
import com.blackrock.savings.dto.TransactionResponse;
import com.blackrock.savings.dto.TransactionValidatorRequest;
import com.blackrock.savings.dto.TransactionValidatorResponse;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TransactionValidatorService {

    private static final double MAX_AMOUNT = 500_000;

    public TransactionValidatorResponse validate(TransactionValidatorRequest request) {

        List<TransactionResponse> valid = new ArrayList<>();
        List<InvalidTransactionResponse> invalid = new ArrayList<>();

        Set<String> seenDates = new HashSet<>();

        for (TransactionResponse tx : request.transactions()) {

            if (tx.date() == null) {
                invalid.add(new InvalidTransactionResponse(tx, "Date cannot be null"));
                continue;
            }

            String dateKey = tx.date().toString();

            if (!seenDates.add(dateKey)) {
                invalid.add(new InvalidTransactionResponse(tx, "Duplicate timestamp"));
                continue;
            }

            if (tx.amount() == null || tx.amount() <= 0) {
                invalid.add(new InvalidTransactionResponse(tx, "Invalid amount"));
                continue;
            }

            if (tx.amount() > MAX_AMOUNT) {
                invalid.add(new InvalidTransactionResponse(tx, "Amount exceeds maximum allowed"));
                continue;
            }

            double expectedCeiling = Math.ceil(tx.amount() / 100.0) * 100;
            double expectedRemanent = expectedCeiling - tx.amount();

            if (!Objects.equals(tx.ceiling(), expectedCeiling)) {
                invalid.add(new InvalidTransactionResponse(tx, "Ceiling mismatch"));
                continue;
            }

            if (!Objects.equals(tx.remanent(), expectedRemanent)) {
                invalid.add(new InvalidTransactionResponse(tx, "Remanent mismatch"));
                continue;
            }

            valid.add(tx);
        }

        return new TransactionValidatorResponse(valid, invalid);
    }
}
