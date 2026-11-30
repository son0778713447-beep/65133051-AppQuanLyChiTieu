package nts.cntt2.quanlychitieu.util;

import java.util.Locale;

import nts.cntt2.quanlychitieu.R;

public final class CategoryIcons {

    private CategoryIcons() {
    }

    public static int iconResFor(String category) {
        if (category == null) {
            return R.drawable.ic_other;
        }
        String normalized = category.trim().toLowerCase(Locale.ROOT);
        if (normalized.contains("ăn") || normalized.contains("uống")) {
            return R.drawable.ic_food;
        }
        if (normalized.contains("đi lại")) {
            return R.drawable.ic_transport;
        }
        if (normalized.contains("mua sắm")) {
            return R.drawable.ic_shopping;
        }
        if (normalized.contains("học")) {
            return R.drawable.ic_education;
        }
        if (normalized.contains("giải trí")) {
            return R.drawable.ic_entertainment;
        }
        if (normalized.contains("sức khỏe")) {
            return R.drawable.ic_health;
        }
        if (normalized.contains("hóa")) {
            return R.drawable.ic_bill;
        }
        if (normalized.contains("lương")) {
            return R.drawable.ic_salary;
        }
        if (normalized.contains("thưởng")) {
            return R.drawable.ic_bonus;
        }
        return R.drawable.ic_other;
    }
}
