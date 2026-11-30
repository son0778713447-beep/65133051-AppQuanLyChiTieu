package nts.cntt2.quanlychitieu.util;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class TransactionFilter {

    private TransactionFilter() {
    }

    public static List<TransactionModel> filter(
            List<TransactionModel> source,
            String query,
            String typeFilter
    ) {
        List<TransactionModel> result = new ArrayList<>();
        if (source == null) {
            return result;
        }

        String normalizedQuery = normalize(query);
        boolean filterType = typeFilter != null
                && !typeFilter.isEmpty()
                && !"ALL".equals(typeFilter);

        for (TransactionModel transaction : source) {
            if (transaction == null) {
                continue;
            }
            if (filterType && !typeFilter.equals(transaction.getType())) {
                continue;
            }
            if (!normalizedQuery.isEmpty()) {
                String category = normalize(transaction.getCategory());
                String note = normalize(transaction.getNote());
                if (!category.contains(normalizedQuery) && !note.contains(normalizedQuery)) {
                    continue;
                }
            }
            result.add(transaction);
        }
        return result;
    }

    public static List<TransactionModel> byDate(List<TransactionModel> source, long millis) {
        List<TransactionModel> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        for (TransactionModel transaction : source) {
            if (transaction == null || transaction.getTimestamp() == null) {
                continue;
            }
            if (DateUtils.isSameDay(transaction.getTimestamp().toDate().getTime(), millis)) {
                result.add(transaction);
            }
        }
        Collections.sort(result, new Comparator<TransactionModel>() {
            @Override
            public int compare(TransactionModel left, TransactionModel right) {
                return right.getTimestamp().compareTo(left.getTimestamp());
            }
        });
        return result;
    }

    /**
     * Chuẩn hóa để tìm kiếm tiếng Việt không cần gõ dấu: "an uong" khớp "Ăn uống".
     */
    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD);
        String withoutMarks = decomposed.replaceAll("\\p{M}+", "");
        return withoutMarks
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }
}
