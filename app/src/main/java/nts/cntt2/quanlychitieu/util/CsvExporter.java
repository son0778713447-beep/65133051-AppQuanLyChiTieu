package nts.cntt2.quanlychitieu.util;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import java.math.BigDecimal;
import java.util.List;

public final class CsvExporter {

    public static final String UTF8_BOM = "\uFEFF";

    private static final String HEADER = "Thời gian,Loại,Danh mục,Số tiền,Ghi chú";

    private CsvExporter() {
    }

    public static String buildCsv(List<TransactionModel> transactions) {
        StringBuilder builder = new StringBuilder();
        builder.append(HEADER).append('\n');
        if (transactions == null) {
            return builder.toString();
        }

        for (TransactionModel transaction : transactions) {
            if (transaction == null) {
                continue;
            }
            String timestamp = transaction.getTimestamp() == null
                    ? ""
                    : DateUtils.formatDateTime(transaction.getTimestamp().toDate().getTime());
            String type = "INCOME".equals(transaction.getType()) ? "Thu nhập" : "Chi tiêu";
            String category = transaction.getCategory();
            if (category == null || category.trim().isEmpty()) {
                category = "Khác";
            }

            builder.append(escape(timestamp)).append(',');
            builder.append(escape(type)).append(',');
            builder.append(escape(category)).append(',');
            builder.append(formatAmount(transaction.getAmount())).append(',');
            builder.append(escape(transaction.getNote())).append('\n');
        }
        return builder.toString();
    }

    static String formatAmount(double amount) {
        return BigDecimal.valueOf(Math.abs(amount))
                .stripTrailingZeros()
                .toPlainString();
    }

    static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
