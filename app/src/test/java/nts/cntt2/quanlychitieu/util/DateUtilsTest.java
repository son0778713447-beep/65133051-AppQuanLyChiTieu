package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class DateUtilsTest {

    private long millis(int year, int month, int day, int hour) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, day, hour, 30, 0);
        return calendar.getTimeInMillis();
    }

    @Test
    public void isSameDay_ignoresTime() {
        long morning = millis(2026, Calendar.NOVEMBER, 30, 8);
        long evening = millis(2026, Calendar.NOVEMBER, 30, 20);
        assertTrue(DateUtils.isSameDay(morning, evening));
        assertFalse(DateUtils.isSameDay(morning, millis(2026, Calendar.DECEMBER, 1, 8)));
    }

    @Test
    public void isSameMonth_comparesYearAndMonth() {
        assertTrue(DateUtils.isSameMonth(
                millis(2026, Calendar.NOVEMBER, 1, 8),
                millis(2026, Calendar.NOVEMBER, 30, 20)
        ));
        assertFalse(DateUtils.isSameMonth(
                millis(2026, Calendar.NOVEMBER, 1, 8),
                millis(2026, Calendar.DECEMBER, 1, 8)
        ));
        assertFalse(DateUtils.isSameMonth(
                millis(2025, Calendar.NOVEMBER, 1, 8),
                millis(2026, Calendar.NOVEMBER, 1, 8)
        ));
    }

    @Test
    public void monthKey_isSortable() {
        assertEquals("2026-11", DateUtils.monthKey(millis(2026, Calendar.NOVEMBER, 30, 20)));
    }

    @Test
    public void formatDate_usesDayMonthYear() {
        assertEquals("30/11/2026", DateUtils.formatDate(millis(2026, Calendar.NOVEMBER, 30, 20)));
    }
}
