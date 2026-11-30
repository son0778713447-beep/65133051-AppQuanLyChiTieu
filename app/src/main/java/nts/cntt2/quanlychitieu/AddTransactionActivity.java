package nts.cntt2.quanlychitieu;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.util.DateUtils;
import nts.cntt2.quanlychitieu.util.MoneyUtils;
import nts.cntt2.quanlychitieu.util.ValidationUtils;
import nts.cntt2.quanlychitieu.util.WindowInsetsUtils;

import java.util.Calendar;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private AddTransactionViewModel viewModel;

    private TextInputLayout tilAmount;
    private TextInputLayout tilCategory;
    private TextInputEditText etAmount;
    private TextInputEditText etNote;
    private AutoCompleteTextView etCategory;
    private MaterialButtonToggleGroup toggleType;
    private TextView tvFormTitle;
    private MaterialButton btnSave;
    private MaterialButton btnPickDate;
    private MaterialButton btnPickTime;
    private ProgressBar progressSave;

    private String transactionId;
    private boolean editMode;
    private long selectedMillis = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);
        WindowInsetsUtils.apply(this);

        viewModel = new ViewModelProvider(this).get(AddTransactionViewModel.class);
        transactionId = getIntent().getStringExtra("transaction_id");
        editMode = transactionId != null && !transactionId.isEmpty();

        bindViews();
        setupCategoryDropdown();
        setupDateTimePickers();

        if (editMode) {
            tvFormTitle.setText(R.string.add_title_edit);
            btnSave.setText(R.string.add_update);
            viewModel.load(transactionId);
        }
        updateDateTimeButtons();

        observeViewModel();
        setupBottomNavigation();
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        btnSave.setOnClickListener(view -> saveTransaction());
    }

    private void bindViews() {
        tilAmount = findViewById(R.id.tilAmount);
        tilCategory = findViewById(R.id.tilCategory);
        etAmount = findViewById(R.id.etAmount);
        etNote = findViewById(R.id.etNote);
        etCategory = findViewById(R.id.etCategory);
        toggleType = findViewById(R.id.toggleType);
        tvFormTitle = findViewById(R.id.tvFormTitle);
        btnSave = findViewById(R.id.btnSave);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        progressSave = findViewById(R.id.progressSave);
    }

    private void setupCategoryDropdown() {
        String[] categories = new String[]{
                "Ăn uống", "Đi lại", "Mua sắm", "Tiền học", "Giải trí",
                "Sức khỏe", "Hóa đơn", "Lương", "Thưởng", "Khác"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        etCategory.setAdapter(adapter);
        etCategory.setOnClickListener(view -> {
            hideKeyboard();
            etCategory.showDropDown();
        });
    }

    private void setupDateTimePickers() {
        btnPickDate.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(selectedMillis);
            new DatePickerDialog(
                    this,
                    (picker, year, month, dayOfMonth) -> {
                        selectedMillis = DateUtils.withDate(selectedMillis, year, month, dayOfMonth);
                        updateDateTimeButtons();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnPickTime.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(selectedMillis);
            new TimePickerDialog(
                    this,
                    (picker, hourOfDay, minute) -> {
                        selectedMillis = DateUtils.withTime(selectedMillis, hourOfDay, minute);
                        updateDateTimeButtons();
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            ).show();
        });
    }

    private void updateDateTimeButtons() {
        btnPickDate.setText(DateUtils.formatDate(selectedMillis));
        btnPickTime.setText(DateUtils.formatTime(selectedMillis));
    }

    private void observeViewModel() {
        viewModel.getEditingTransaction().observe(this, transaction -> {
            if (transaction != null) {
                populate(transaction);
            }
        });

        viewModel.getLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressSave.setVisibility(busy ? View.VISIBLE : View.GONE);
            btnSave.setEnabled(!busy);
        });

        viewModel.getSaved().observe(this, saved -> {
            if (Boolean.TRUE.equals(saved)) {
                Toast.makeText(
                        this,
                        editMode ? R.string.add_updated : R.string.add_saved,
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });
    }

    private void populate(TransactionModel transaction) {
        boolean income = "INCOME".equals(transaction.getType());
        toggleType.check(income ? R.id.btnTypeIncome : R.id.btnTypeExpense);

        etAmount.setText(String.format(Locale.US, "%.0f", Math.abs(transaction.getAmount())));
        etAmount.setSelection(etAmount.getText() == null ? 0 : etAmount.getText().length());
        etCategory.setText(transaction.getCategory() == null ? "" : transaction.getCategory(), false);
        etNote.setText(transaction.getNote() == null ? "" : transaction.getNote());

        if (transaction.getTimestamp() != null) {
            selectedMillis = transaction.getTimestamp().toDate().getTime();
            updateDateTimeButtons();
        }
    }

    private void saveTransaction() {
        tilAmount.setError(null);
        tilCategory.setError(null);

        double amount;
        try {
            amount = MoneyUtils.parseAmount(textOf(etAmount));
        } catch (IllegalArgumentException exception) {
            tilAmount.setError(exception.getMessage());
            return;
        }

        String category = textOf(etCategory).trim();
        if (!ValidationUtils.isValidCategory(category)) {
            tilCategory.setError(getString(R.string.add_category_required));
            return;
        }

        String type = toggleType.getCheckedButtonId() == R.id.btnTypeIncome
                ? "INCOME"
                : "EXPENSE";
        String note = ValidationUtils.normalizeNote(textOf(etNote));

        viewModel.save(
                editMode ? transactionId : null,
                type,
                amount,
                category,
                note,
                selectedMillis
        );
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_add);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_add) {
                return true;
            }

            Intent intent = new Intent(this, MainActivity.class);
            if (id == R.id.nav_calendar) {
                intent.putExtra("open_calendar", true);
            } else if (id == R.id.nav_report) {
                intent.putExtra("open_report", true);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
            return true;
        });
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String textOf(AutoCompleteTextView input) {
        return input.getText() == null ? "" : input.getText().toString();
    }
}
