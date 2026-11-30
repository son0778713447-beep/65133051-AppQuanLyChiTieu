package nts.cntt2.quanlychitieu.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.firebase.Timestamp;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;

public class CsvExporterTest {

    private long millis(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, day, hour, minute, 0);
        return calendar.getTimeInMillis();
    }

    private TransactionModel transaction(
            String type,
            double amount,
            String category,
            String note,
            long millis
    ) {
        return new TransactionModel(
                "uid",
                type,
                amount,
                category,
                new Timestamp(new Date(millis)),
                note
        );
    }

    @Test
    public void buildCsv_writesHeaderAndFormattedRows() {
        String csv = CsvExporter.buildCsv(Collections.singletonList(
                transaction("EXPENSE", 50_000, "Ăn uống", "Cơm trưa",
                        millis(2026, Calendar.NOVEMBER, 30, 12, 30))
        ));

        String[] lines = csv.split("\n");
        assertEquals("Thời gian,Loại,Danh mục,Số tiền,Ghi chú", lines[0]);
        assertEquals("30/11/2026 12:30,Chi tiêu,Ăn uống,50000,Cơm trưa", lines[1]);
    }

    @Test
    public void buildCsv_labelsIncomeTransactions() {
        String csv = CsvExporter.buildCsv(Collections.singletonList(
                transaction("INCOME", 5_000_000, "Lương", "",
                        millis(2026, Calendar.NOVEMBER, 1, 8, 0))
        ));

        assertTrue(csv.contains(",Thu nhập,Lương,5000000,"));
    }

    @Test
    public void buildCsv_escapesCommasQuotesAndNewlines() {
        String csv = CsvExporter.buildCsv(Collections.singletonList(
                transaction("EXPENSE", 20_000, "Mua sắm", "Áo, quần\nvà \"giày\"",
                        millis(2026, Calendar.NOVEMBER, 30, 9, 0))
        ));

        assertTrue(csv.contains("\"Áo, quần\nvà \"\"giày\"\"\""));
    }

    @Test
    public void buildCsv_handlesNullCategoryAndNote() {
        String csv = CsvExporter.buildCsv(Collections.singletonList(
                transaction("EXPENSE", 10_000, null, null,
                        millis(2026, Calendar.NOVEMBER, 30, 9, 0))
        ));

        assertTrue(csv.contains(",Chi tiêu,Khác,10000,"));
    }

    @Test
    public void buildCsv_emptyListContainsOnlyHeader() {
        String csv = CsvExporter.buildCsv(Collections.emptyList());

        assertEquals("Thời gian,Loại,Danh mục,Số tiền,Ghi chú\n", csv);
    }

    @Test
    public void csvBom_isUtf8BomForExcel() {
        assertEquals("\uFEFF", CsvExporter.UTF8_BOM);
    }
}
