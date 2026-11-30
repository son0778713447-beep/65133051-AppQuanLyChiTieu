package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MoneyUtilsTest {

    @Test
    public void formatVnd_usesVietnameseGrouping() {
        assertEquals("1.000.000 đ", MoneyUtils.formatVnd(1_000_000));
        assertEquals("0 đ", MoneyUtils.formatVnd(0));
    }

    @Test
    public void formatSignedVnd_addsDirection() {
        assertEquals("+ 5.000 đ", MoneyUtils.formatSignedVnd(5_000, true));
        assertEquals("- 5.000 đ", MoneyUtils.formatSignedVnd(-5_000, false));
    }

    @Test
    public void parseAmount_acceptsGroupingSeparatorsAndSpaces() {
        assertEquals(1_000_000d, MoneyUtils.parseAmount("1.000.000"), 0.001);
        assertEquals(1_000_000d, MoneyUtils.parseAmount("1,000,000"), 0.001);
        assertEquals(250_000d, MoneyUtils.parseAmount(" 250000 "), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseAmount_rejectsZero() {
        MoneyUtils.parseAmount("0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseAmount_rejectsNegative() {
        MoneyUtils.parseAmount("-5000");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseAmount_rejectsText() {
        MoneyUtils.parseAmount("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseAmount_rejectsEmpty() {
        MoneyUtils.parseAmount("   ");
    }
}
