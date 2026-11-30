package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.firebase.Timestamp;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class BudgetCalculatorTest {

    private long millis(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, day, 12, 0, 0);
        return calendar.getTimeInMillis();
    }

    private TransactionModel transaction(String type, double amount, String category, long millis) {
        Timestamp timestamp = millis == 0 ? null : new Timestamp(new Date(millis));
        return new TransactionModel("uid", type, amount, category, timestamp, "note");
    }

    private List<TransactionModel> sampleTransactions() {
        return Arrays.asList(
                transaction("INCOME", 5_000_000, "Lương", millis(2026, Calendar.NOVEMBER, 1)),
                transaction("EXPENSE", 1_000_000, "Ăn uống", millis(2026, Calendar.NOVEMBER, 10)),
                transaction("EXPENSE", 200_000, "Đi lại", millis(2026, Calendar.NOVEMBER, 14)),
                transaction("EXPENSE", 500_000, "Mua sắm", millis(2026, Calendar.OCTOBER, 30))
        );
    }

    @Test
    public void calculate_usesAllTimeBalanceAndCurrentMonthBudget() {
        long now = millis(2026, Calendar.NOVEMBER, 15);

        BudgetSummary summary = BudgetCalculator.calculate(sampleTransactions(), 2_000_000, now);

        assertEquals(3_300_000, summary.totalBalance, 0.001);
        assertEquals(5_000_000, summary.monthlyIncome, 0.001);
        assertEquals(1_200_000, summary.monthlyExpense, 0.001);
        assertEquals(800_000, summary.remaining, 0.001);
        assertEquals(60, summary.percentUsed, 0.001);
    }

    @Test
    public void calculate_withoutBudgetDoesNotDivideByZero() {
        BudgetSummary summary = BudgetCalculator.calculate(sampleTransactions(), 0, millis(2026, Calendar.NOVEMBER, 15));
        assertEquals(0, summary.percentUsed, 0.001);
        assertEquals(-1_200_000, summary.remaining, 0.001);
    }

    @Test
    public void calculate_ignoresNullTimestampAndNullList() {
        List<TransactionModel> transactions = Arrays.asList(
                transaction("EXPENSE", 999_999, "Khác", 0)
        );
        BudgetSummary summary = BudgetCalculator.calculate(transactions, 1_000_000, millis(2026, Calendar.NOVEMBER, 15));
        assertEquals(0, summary.totalBalance, 0.001);
        assertEquals(0, summary.monthlyExpense, 0.001);

        BudgetSummary empty = BudgetCalculator.calculate(null, 1_000_000, millis(2026, Calendar.NOVEMBER, 15));
        assertEquals(0, empty.totalBalance, 0.001);
    }

    @Test
    public void categoryTotals_filtersByTypeAndCurrentMonth() {
        long now = millis(2026, Calendar.NOVEMBER, 15);

        Map<String, Double> expenses = BudgetCalculator.categoryTotals(sampleTransactions(), "EXPENSE", now);
        assertEquals(2, expenses.size());
        assertEquals(1_000_000, expenses.get("Ăn uống"), 0.001);
        assertEquals(200_000, expenses.get("Đi lại"), 0.001);
        assertFalse(expenses.containsKey("Mua sắm"));

        Map<String, Double> income = BudgetCalculator.categoryTotals(sampleTransactions(), "INCOME", now);
        assertEquals(1, income.size());
        assertEquals(5_000_000, income.get("Lương"), 0.001);
        assertTrue(income.containsKey("Lương"));
    }
}
