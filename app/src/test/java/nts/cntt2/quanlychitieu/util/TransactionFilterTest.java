package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.firebase.Timestamp;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class TransactionFilterTest {

    private long millis(int year, int month, int day, int hour) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, day, hour, 0, 0);
        return calendar.getTimeInMillis();
    }

    private TransactionModel transaction(
            String type,
            double amount,
            String category,
            String note,
            long millis
    ) {
        Timestamp timestamp = millis == 0 ? null : new Timestamp(new Date(millis));
        return new TransactionModel("uid", type, amount, category, timestamp, note);
    }

    private List<TransactionModel> sample() {
        return Arrays.asList(
                transaction("EXPENSE", 50_000, "Ăn uống", "Cơm trưa", millis(2026, Calendar.NOVEMBER, 30, 12)),
                transaction("EXPENSE", 30_000, "Đi lại", "Grab", millis(2026, Calendar.NOVEMBER, 30, 8)),
                transaction("INCOME", 5_000_000, "Lương", "Tháng 11", millis(2026, Calendar.NOVEMBER, 29, 9))
        );
    }

    @Test
    public void filter_withEmptyQueryAndAllTypeReturnsEverything() {
        List<TransactionModel> result = TransactionFilter.filter(sample(), "", "ALL");

        assertEquals(3, result.size());
    }

    @Test
    public void filter_byTypeKeepsOnlyMatchingTransactions() {
        List<TransactionModel> expenses = TransactionFilter.filter(sample(), null, "EXPENSE");
        List<TransactionModel> incomes = TransactionFilter.filter(sample(), null, "INCOME");

        assertEquals(2, expenses.size());
        assertTrue("EXPENSE".equals(expenses.get(0).getType()));
        assertEquals(1, incomes.size());
        assertEquals("Lương", incomes.get(0).getCategory());
    }

    @Test
    public void filter_queryMatchesCategoryWithoutVietnameseDiacritics() {
        List<TransactionModel> result = TransactionFilter.filter(sample(), "an uong", "ALL");

        assertEquals(1, result.size());
        assertEquals("Ăn uống", result.get(0).getCategory());
    }

    @Test
    public void filter_queryMatchesNoteCaseInsensitively() {
        List<TransactionModel> result = TransactionFilter.filter(sample(), "grab", "ALL");

        assertEquals(1, result.size());
        assertEquals("Đi lại", result.get(0).getCategory());
    }

    @Test
    public void filter_queryWithoutMatchReturnsEmptyList() {
        List<TransactionModel> result = TransactionFilter.filter(sample(), "xăng xe", "ALL");

        assertTrue(result.isEmpty());
    }

    @Test
    public void filter_nullSourceReturnsEmptyList() {
        List<TransactionModel> result = TransactionFilter.filter(null, "abc", "ALL");

        assertTrue(result.isEmpty());
    }

    @Test
    public void filter_nullCategoryAndNoteDoNotCrash() {
        List<TransactionModel> result = TransactionFilter.filter(
                Arrays.asList(transaction("EXPENSE", 10_000, null, null, 0)),
                "abc",
                "ALL"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    public void byDate_returnsOnlyThatDayNewestFirst() {
        List<TransactionModel> result = TransactionFilter.byDate(
                sample(),
                millis(2026, Calendar.NOVEMBER, 30, 18)
        );

        assertEquals(2, result.size());
        assertEquals("Ăn uống", result.get(0).getCategory());
        assertEquals("Đi lại", result.get(1).getCategory());
    }

    @Test
    public void byDate_ignoresTransactionsWithoutTimestamp() {
        List<TransactionModel> result = TransactionFilter.byDate(
                Arrays.asList(transaction("EXPENSE", 10_000, "Khác", "", 0)),
                millis(2026, Calendar.NOVEMBER, 30, 18)
        );

        assertTrue(result.isEmpty());
    }
}
