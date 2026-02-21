package com.blackrock.savings.service;

import com.blackrock.savings.dto.*;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.util.*;

@Service
public class TemporalConstraintService {

    public TemporalFilterResponse applyTemporalRules(TemporalFilterRequest request) {

        List<TransactionResponse> transactions =
                new ArrayList<>(request.transactions());

        if (transactions.isEmpty()) {
            return new TemporalFilterResponse(0.0, 0.0, List.of());
        }

        transactions.sort(Comparator.comparing(TransactionResponse::date));

        long[] times = new long[transactions.size()];
        for (int i = 0; i < transactions.size(); i++) {
            times[i] = transactions.get(i).date()
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli();
        }

        applyQRules(transactions, times, request.q());
        applyPRules(transactions, times, request.p());

        double totalAmount = transactions.stream()
                .mapToDouble(TransactionResponse::amount)
                .sum();

        double totalCeiling = transactions.stream()
                .mapToDouble(TransactionResponse::ceiling)
                .sum();

        double[] prefix = buildPrefix(transactions);

        List<SavingsByDateResponse> grouped =
                applyKGrouping(transactions, times, prefix, request.k());

        return new TemporalFilterResponse(
                totalAmount,
                totalCeiling,
                grouped
        );
    }

    private void applyQRules(List<TransactionResponse> transactions,
                             long[] times,
                             List<PeriodQ> qPeriods) {

        if (qPeriods == null || qPeriods.isEmpty()) return;

        qPeriods.sort(Comparator.comparing(PeriodQ::start));

        PriorityQueue<PeriodQWrapper> active =
                new PriorityQueue<>((a, b) -> Long.compare(b.start, a.start));

        int qIndex = 0;

        for (int i = 0; i < transactions.size(); i++) {

            long txTime = times[i];

            while (qIndex < qPeriods.size()) {
                PeriodQ q = qPeriods.get(qIndex);
                long start = q.start().toInstant(ZoneOffset.UTC).toEpochMilli();
                if (start <= txTime) {
                    long end = q.end().toInstant(ZoneOffset.UTC).toEpochMilli();
                    active.add(new PeriodQWrapper(start, end, q.fixed()));
                    qIndex++;
                } else {
                    break;
                }
            }

            while (!active.isEmpty() && active.peek().end < txTime) {
                active.poll();
            }

            if (!active.isEmpty()) {
                PeriodQWrapper selected = active.peek();
                TransactionResponse tx = transactions.get(i);
                transactions.set(i,
                        new TransactionResponse(
                                tx.date(),
                                tx.amount(),
                                tx.ceiling(),
                                selected.fixed
                        )
                );
            }
        }
    }

    private void applyPRules(List<TransactionResponse> transactions,
                             long[] times,
                             List<PeriodP> pPeriods) {

        if (pPeriods == null || pPeriods.isEmpty()) return;

        List<Event> events = new ArrayList<>();

        for (PeriodP p : pPeriods) {
            long start = p.start().toInstant(ZoneOffset.UTC).toEpochMilli();
            long end = p.end().toInstant(ZoneOffset.UTC).toEpochMilli();
            events.add(new Event(start, p.extra()));
            events.add(new Event(end + 1, -p.extra()));
        }

        events.sort(Comparator.comparingLong(e -> e.time));

        double running = 0;
        int eIndex = 0;

        for (int i = 0; i < transactions.size(); i++) {

            long txTime = times[i];

            while (eIndex < events.size() && events.get(eIndex).time <= txTime) {
                running += events.get(eIndex).delta;
                eIndex++;
            }

            if (running != 0) {
                TransactionResponse tx = transactions.get(i);
                transactions.set(i,
                        new TransactionResponse(
                                tx.date(),
                                tx.amount(),
                                tx.ceiling(),
                                tx.remanent() + running
                        )
                );
            }
        }
    }

    private double[] buildPrefix(List<TransactionResponse> transactions) {

        double[] prefix = new double[transactions.size()];
        prefix[0] = transactions.get(0).remanent();

        for (int i = 1; i < transactions.size(); i++) {
            prefix[i] = prefix[i - 1] + transactions.get(i).remanent();
        }

        return prefix;
    }

    private List<SavingsByDateResponse> applyKGrouping(
            List<TransactionResponse> transactions,
            long[] times,
            double[] prefix,
            List<PeriodK> kPeriods) {

        if (kPeriods == null || kPeriods.isEmpty())
            return List.of();

        List<SavingsByDateResponse> result = new ArrayList<>();

        for (PeriodK k : kPeriods) {

            long start = k.start().toInstant(ZoneOffset.UTC).toEpochMilli();
            long end = k.end().toInstant(ZoneOffset.UTC).toEpochMilli();

            int left = lowerBound(times, start);
            int right = upperBound(times, end);

            double sum = 0;

            if (left <= right && left < transactions.size() && right >= 0) {
                sum = prefix[right] - (left > 0 ? prefix[left - 1] : 0);
            }

            result.add(new SavingsByDateResponse(
                    k.start(),
                    k.end(),
                    sum,
                    0.0,
                    0.0
            ));
        }

        return result;
    }

    private int lowerBound(long[] arr, long target) {
        int l = 0, r = arr.length - 1;
        int ans = arr.length;
        while (l <= r) {
            int mid = (l + r) >>> 1;
            if (arr[mid] >= target) {
                ans = mid;
                r = mid - 1;
            } else {
                l = mid + 1;
            }
        }
        return ans;
    }

    private int upperBound(long[] arr, long target) {
        int l = 0, r = arr.length - 1;
        int ans = -1;
        while (l <= r) {
            int mid = (l + r) >>> 1;
            if (arr[mid] <= target) {
                ans = mid;
                l = mid + 1;
            } else {
                r = mid - 1;
            }
        }
        return ans;
    }

    private static class PeriodQWrapper {
        long start;
        long end;
        double fixed;

        PeriodQWrapper(long start, long end, double fixed) {
            this.start = start;
            this.end = end;
            this.fixed = fixed;
        }
    }

    private static class Event {
        long time;
        double delta;

        Event(long time, double delta) {
            this.time = time;
            this.delta = delta;
        }
    }
}