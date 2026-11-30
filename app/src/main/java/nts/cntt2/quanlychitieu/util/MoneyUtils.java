package nts.cntt2.quanlychitieu.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class MoneyUtils {

    private static final Locale VIETNAM = Locale.forLanguageTag("vi-VN");

    private MoneyUtils() {
    }

    public static String formatVnd(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(VIETNAM);
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(amount) + " đ";
    }

    public static String formatSignedVnd(double amount, boolean income) {
        return (income ? "+ " : "- ") + formatVnd(Math.abs(amount));
    }

    /**
     * Chấp nhận "1000000", "1.000.000", "1,000,000" và khoảng trắng.
     * VND không dùng phần lẻ trong ứng dụng này nên mọi dấu phân cách được bỏ qua.
     */
    public static double parseAmount(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Vui lòng nhập số tiền");
        }
        String cleaned = raw.trim().replace(".", "").replace(",", "").replace(" ", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập số tiền");
        }
        final double value;
        try {
            value = Double.parseDouble(cleaned);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Số tiền không hợp lệ");
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        }
        return value;
    }
}
