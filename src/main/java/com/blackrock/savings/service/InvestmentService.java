package com.blackrock.savings.service;

import com.blackrock.savings.dto.SavingsByDateResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InvestmentService {

    private final TaxService taxService;

    public InvestmentService(TaxService taxService) {
        this.taxService = taxService;
    }

    public List<SavingsByDateResponse> calculateReturns(
            List<SavingsByDateResponse> savings,
            int age,
            double wage,
            double inflation,
            double rate,
            boolean isNps) {

        int years = age < 60 ? 60 - age : 5;

        List<SavingsByDateResponse> result = new ArrayList<>();

        for (SavingsByDateResponse s : savings) {

            double invested = s.amount();

            double future = invested * Math.pow(1 + rate, years);

            double real = future / Math.pow(1 + inflation / 100.0, years);

            double profit = real - invested;

            double taxBenefit = 0;

            if (isNps) {
                double annualIncome = wage;
                double deduction = Math.min(
                        invested,
                        Math.min(annualIncome * 0.10, 200000)
                );

                taxBenefit = taxService.calculateTax(annualIncome)
                        - taxService.calculateTax(annualIncome - deduction);
            }

            result.add(new SavingsByDateResponse(
                    s.start(),
                    s.end(),
                    invested,
                    profit,
                    taxBenefit
            ));
        }

        return result;
    }
}