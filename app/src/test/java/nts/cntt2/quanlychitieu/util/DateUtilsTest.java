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

    @Test
    public void withDate_replacesDayAndKeepsTime() {
        long original = millis(2026, Calendar.NOVEMBER, 30, 20);

        long changed = DateUtils.withDate(original, 2026, Calendar.DECEMBER, 5);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(changed);
        assertEquals(2026, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, calendar.get(Calendar.MONTH));
        assertEquals(5, calendar.get(Calendar.DAY_OF_MONTH));
        assertEquals(20, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, calendar.get(Calendar.MINUTE));
    }

    @Test
    public void withTime_replacesTimeAndKeepsDate() {
        long original = millis(2026, Calendar.NOVEMBER, 30, 20);

        long changed = DateUtils.withTime(original, 7, 15);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(changed);
        assertEquals(2026, calendar.get(Calendar.YEAR));
        assertEquals(Calendar.NOVEMBER, calendar.get(Calendar.MONTH));
        assertEquals(30, calendar.get(Calendar.DAY_OF_MONTH));
        assertEquals(7, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals(15, calendar.get(Calendar.MINUTE));
        assertEquals(0, calendar.get(Calendar.SECOND));
    }
}
