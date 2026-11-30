package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import nts.cntt2.quanlychitieu.R;

public class CategoryIconsTest {

    @Test
    public void mapsFoodCategory() {
        assertEquals(R.drawable.ic_food, CategoryIcons.iconResFor("Ăn uống"));
    }

    @Test
    public void mapsTransportCategory() {
        assertEquals(R.drawable.ic_transport, CategoryIcons.iconResFor("Đi lại"));
    }

    @Test
    public void mapsShoppingCategory() {
        assertEquals(R.drawable.ic_shopping, CategoryIcons.iconResFor("Mua sắm"));
    }

    @Test
    public void mapsEducationCategory() {
        assertEquals(R.drawable.ic_education, CategoryIcons.iconResFor("Tiền học"));
    }

    @Test
    public void mapsEntertainmentCategory() {
        assertEquals(R.drawable.ic_entertainment, CategoryIcons.iconResFor("Giải trí"));
    }

    @Test
    public void mapsHealthCategory() {
        assertEquals(R.drawable.ic_health, CategoryIcons.iconResFor("Sức khỏe"));
    }

    @Test
    public void mapsBillCategory() {
        assertEquals(R.drawable.ic_bill, CategoryIcons.iconResFor("Hóa đơn"));
    }

    @Test
    public void mapsSalaryCategory() {
        assertEquals(R.drawable.ic_salary, CategoryIcons.iconResFor("Lương"));
    }

    @Test
    public void mapsBonusCategory() {
        assertEquals(R.drawable.ic_bonus, CategoryIcons.iconResFor("Thưởng"));
    }

    @Test
    public void mapsUnknownCategoryToOther() {
        assertEquals(R.drawable.ic_other, CategoryIcons.iconResFor("Khác"));
    }

    @Test
    public void mapsNullCategoryToOther() {
        assertEquals(R.drawable.ic_other, CategoryIcons.iconResFor(null));
    }
}
