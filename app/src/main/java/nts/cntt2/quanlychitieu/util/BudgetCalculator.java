package nts.cntt2.quanlychitieu.util;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BudgetCalculator {

    private BudgetCalculator() {
    }

    public static BudgetSummary calculate(
            List<TransactionModel> transactions,
            double monthlyBudget,
            long nowMillis
    ) {
        double balance = 0;
        double monthlyIncome = 0;
        double monthlyExpense = 0;

        if (transactions != null) {
            for (TransactionModel transaction : transactions) {
                if (transaction == null || transaction.getTimestamp() == null) {
                    continue;
                }
                boolean income = isIncome(transaction);
                double amount = Math.abs(transaction.getAmount());
                balance += income ? amount : -amount;

                long timestamp = transaction.getTimestamp().toDate().getTime();
                if (DateUtils.isSameMonth(timestamp, nowMillis)) {
                    if (income) {
                        monthlyIncome += amount;
                    } else {
                        monthlyExpense += amount;
                    }
                }
            }
        }

        double remaining = monthlyBudget - monthlyExpense;
        double percentUsed = monthlyBudget > 0 ? (monthlyExpense / monthlyBudget) * 100.0 : 0.0;
        return new BudgetSummary(
                balance,
                monthlyIncome,
                monthlyExpense,
                monthlyBudget,
                remaining,
                percentUsed
        );
    }

    public static Map<String, Double> categoryTotals(
            List<TransactionModel> transactions,
            String type,
            long nowMillis
    ) {
        Map<String, Double> totals = new LinkedHashMap<>();
        if (transactions == null) {
            return totals;
        }
        boolean wantIncome = "INCOME".equals(type);
        for (TransactionModel transaction : transactions) {
            if (transaction == null || transaction.getTimestamp() == null) {
                continue;
            }
            if (isIncome(transaction) != wantIncome) {
                continue;
            }
            long timestamp = transaction.getTimestamp().toDate().getTime();
            if (!DateUtils.isSameMonth(timestamp, nowMillis)) {
                continue;
            }
            String category = transaction.getCategory();
            if (category == null || category.trim().isEmpty()) {
                category = "Khác";
            }
            double current = totals.containsKey(category) ? totals.get(category) : 0.0;
            totals.put(category, current + Math.abs(transaction.getAmount()));
        }

        List<Map.Entry<String, Double>> entries = new ArrayList<>(totals.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<String, Double>>() {
            @Override
            public int compare(Map.Entry<String, Double> left, Map.Entry<String, Double> right) {
                return Double.compare(right.getValue(), left.getValue());
            }
        });
        Map<String, Double> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    private static boolean isIncome(TransactionModel transaction) {
        return "INCOME".equals(transaction.getType());
    }
}
