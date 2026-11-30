package nts.cntt2.quanlychitieu;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.data.model.UserModel;
import nts.cntt2.quanlychitieu.util.BudgetSummary;
import nts.cntt2.quanlychitieu.util.DateUtils;
import nts.cntt2.quanlychitieu.util.MoneyUtils;
import nts.cntt2.quanlychitieu.util.WindowInsetsUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements TransactionAdapter.Listener {

    private static final int[] CHART_COLOR_RES = {
            R.color.chart_1,
            R.color.chart_2,
            R.color.chart_3,
            R.color.chart_4,
            R.color.chart_5,
            R.color.chart_6,
            R.color.chart_7,
            R.color.chart_8
    };

    private int[] chartColors = new int[0];

    private MainViewModel viewModel;
    private TransactionAdapter adapter;
    private TransactionAdapter calendarAdapter;

    private TextView tvUserEmail;
    private TextView tvBalance;
    private TextView tvMonthlyIncome;
    private TextView tvMonthlyExpense;
    private TextView tvBudgetDisplay;
    private TextView tvBudgetStatus;
    private TextView tvHistoryCount;
    private TextView tvSelectedDateTitle;
    private TextView tvReportTotal;

    private View emptyHistory;
    private View emptyCalendar;
    private View emptyReport;
    private View cardWallet;
    private ProgressBar pbBudget;
    private ProgressBar progressMain;
    private RecyclerView rvTransactions;
    private RecyclerView rvCalendarTransactions;
    private android.widget.CalendarView calendarView;
    private PieChart pieChart;

    private View lnMainContent;
    private View layoutCalendarView;
    private View layoutReportView;
    private BottomNavigationView bottomNavigation;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupType;
    private MaterialButtonToggleGroup toggleReport;

    private double currentBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        if (!viewModel.isLoggedIn()) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_main);
        WindowInsetsUtils.apply(this);
        bindViews();
        setupLists();
        setupSearchAndFilters();
        setupCalendar();
        setupReport();
        setupBottomNavigation();
        observeViewModel();

        tvUserEmail.setText(viewModel.getCurrentEmail());
        updateCalendarTitle(viewModel.getSelectedDate());
        viewModel.start();
    }

    private void bindViews() {
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvBalance = findViewById(R.id.tvBalance);
        tvMonthlyIncome = findViewById(R.id.tvMonthlyIncome);
        tvMonthlyExpense = findViewById(R.id.tvMonthlyExpense);
        tvBudgetDisplay = findViewById(R.id.tvBudgetDisplay);
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus);
        tvHistoryCount = findViewById(R.id.tvHistoryCount);
        tvSelectedDateTitle = findViewById(R.id.tvSelectedDateTitle);
        tvReportTotal = findViewById(R.id.tvReportTotal);

        emptyHistory = findViewById(R.id.emptyHistory);
        emptyCalendar = findViewById(R.id.emptyCalendar);
        emptyReport = findViewById(R.id.emptyReport);
        bindEmptyState(
                emptyHistory,
                R.drawable.ic_receipt,
                R.string.main_empty_title,
                R.string.main_empty_message
        );
        bindEmptyState(
                emptyCalendar,
                R.drawable.ic_calendar,
                R.string.main_empty_calendar_title,
                R.string.main_empty_calendar_message
        );
        bindEmptyState(
                emptyReport,
                R.drawable.ic_chart,
                R.string.main_empty_report_title,
                R.string.main_empty_report_message
        );

        cardWallet = findViewById(R.id.cardWallet);
        pbBudget = findViewById(R.id.pbBudget);
        progressMain = findViewById(R.id.progressMain);
        rvTransactions = findViewById(R.id.rvTransactions);
        rvCalendarTransactions = findViewById(R.id.rvCalendarTransactions);
        calendarView = findViewById(R.id.calendarView);
        pieChart = findViewById(R.id.pieChart);

        lnMainContent = findViewById(R.id.lnMainContent);
        layoutCalendarView = findViewById(R.id.layoutCalendarView);
        layoutReportView = findViewById(R.id.layoutReportView);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        etSearch = findViewById(R.id.etSearch);
        chipGroupType = findViewById(R.id.chipGroupType);
        toggleReport = findViewById(R.id.toggleReport);

        findViewById(R.id.btnSettings).setOnClickListener(
                view -> startActivity(new Intent(this, SettingsActivity.class))
        );
        tvBudgetDisplay.setOnClickListener(view -> showBudgetDialog());
        cardWallet.setOnClickListener(view -> showBudgetDialog());

        chartColors = new int[CHART_COLOR_RES.length];
        for (int index = 0; index < CHART_COLOR_RES.length; index++) {
            chartColors[index] = ContextCompat.getColor(this, CHART_COLOR_RES[index]);
        }
    }

    private void setupLists() {
        adapter = new TransactionAdapter(this);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);

        calendarAdapter = new TransactionAdapter(this);
        rvCalendarTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvCalendarTransactions.setAdapter(calendarAdapter);
    }

    private void setupSearchAndFilters() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                viewModel.setSearchQuery(editable.toString());
            }
        });

        chipGroupType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipIncome) {
                viewModel.setTypeFilter("INCOME");
            } else if (checkedId == R.id.chipExpense) {
                viewModel.setTypeFilter("EXPENSE");
            } else {
                viewModel.setTypeFilter("ALL");
            }
        });
    }

    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth, 0, 0, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            long millis = calendar.getTimeInMillis();
            viewModel.selectDate(millis);
            updateCalendarTitle(millis);
        });
    }

    private void setupReport() {
        toggleReport.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            viewModel.setReportType(
                    checkedId == R.id.btnReportIncome ? "INCOME" : "EXPENSE"
            );
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_add) {
                startActivity(new Intent(this, AddTransactionActivity.class));
                return false;
            }
            if (id == R.id.nav_calendar) {
                showTab(R.id.nav_calendar);
            } else if (id == R.id.nav_report) {
                showTab(R.id.nav_report);
            } else {
                showTab(R.id.nav_home);
            }
            return true;
        });

        if (getIntent().getBooleanExtra("open_calendar", false)) {
            bottomNavigation.setSelectedItemId(R.id.nav_calendar);
        } else if (getIntent().getBooleanExtra("open_report", false)) {
            bottomNavigation.setSelectedItemId(R.id.nav_report);
        } else {
            showTab(R.id.nav_home);
        }
    }

    private void showTab(int itemId) {
        lnMainContent.setVisibility(itemId == R.id.nav_home ? View.VISIBLE : View.GONE);
        layoutCalendarView.setVisibility(itemId == R.id.nav_calendar ? View.VISIBLE : View.GONE);
        layoutReportView.setVisibility(itemId == R.id.nav_report ? View.VISIBLE : View.GONE);

        if (itemId == R.id.nav_calendar) {
            updateCalendarTitle(viewModel.getSelectedDate());
        }
    }

    private void observeViewModel() {
        viewModel.getUser().observe(this, user -> {
            if (user != null && user.getEmail() != null && !user.getEmail().isEmpty()) {
                tvUserEmail.setText(user.getEmail());
            }
        });

        viewModel.getBudgetSummary().observe(this, this::renderBudget);

        viewModel.getVisibleTransactions().observe(this, transactions -> {
            adapter.submitList(transactions);
            updateHistoryState(transactions);
        });

        viewModel.getCalendarTransactions().observe(this, transactions -> {
            calendarAdapter.submitList(transactions);
            boolean empty = transactions == null || transactions.isEmpty();
            emptyCalendar.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getCategoryTotals().observe(this, this::renderChart);

        viewModel.getLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressMain.setVisibility(busy ? View.VISIBLE : View.GONE);
            if (busy) {
                emptyHistory.setVisibility(View.GONE);
            } else {
                updateHistoryState(adapter.getCurrentList());
            }
        });

        viewModel.getErrorMessage().observe(this, message -> {
            if (message == null) {
                return;
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            viewModel.clearError();
            if (getString(R.string.session_expired).equals(message)) {
                openLogin();
            }
        });
    }

    private void renderBudget(BudgetSummary summary) {
        if (summary == null) {
            return;
        }
        currentBudget = summary.monthlyBudget;

        tvBalance.setText(MoneyUtils.formatVnd(summary.totalBalance));
        tvMonthlyIncome.setText(MoneyUtils.formatVnd(summary.monthlyIncome));
        tvMonthlyExpense.setText(MoneyUtils.formatVnd(summary.monthlyExpense));

        if (summary.monthlyBudget <= 0) {
            pbBudget.setProgress(0);
            tvBudgetDisplay.setText(R.string.main_budget_unset);
            tvBudgetStatus.setText(R.string.main_budget_unset);
            applyBudgetState(false, R.color.budget_progress);
            return;
        }

        int percent = (int) Math.round(summary.percentUsed);
        pbBudget.setProgress(Math.max(0, Math.min(100, percent)));
        tvBudgetDisplay.setText(
                getString(R.string.main_budget_label, MoneyUtils.formatVnd(summary.monthlyBudget))
        );

        if (summary.remaining < 0) {
            tvBudgetStatus.setText(
                    getString(R.string.main_budget_over, MoneyUtils.formatVnd(-summary.remaining))
            );
            applyBudgetState(true, R.color.expense_red);
        } else {
            tvBudgetStatus.setText(
                    getString(R.string.main_budget_left, MoneyUtils.formatVnd(summary.remaining))
            );
            applyBudgetState(false, R.color.budget_progress);
        }
    }

    private void applyBudgetState(boolean overBudget, int progressColorRes) {
        tvBudgetStatus.setBackgroundResource(
                overBudget ? R.drawable.bg_status_pill_over : R.drawable.bg_status_pill
        );
        tvBudgetStatus.setTextColor(ContextCompat.getColor(
                this,
                overBudget ? R.color.wallet_status_over_text : R.color.wallet_text_soft
        ));
        pbBudget.setProgressTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, progressColorRes))
        );
    }

    private void bindEmptyState(View root, int iconRes, int titleRes, int messageRes) {
        ImageView icon = root.findViewById(R.id.ivEmptyIcon);
        TextView title = root.findViewById(R.id.tvEmptyTitle);
        TextView message = root.findViewById(R.id.tvEmptyMessage);
        icon.setImageResource(iconRes);
        title.setText(titleRes);
        message.setText(messageRes);
    }

    private void updateHistoryState(List<TransactionModel> transactions) {
        int count = transactions == null ? 0 : transactions.size();
        tvHistoryCount.setText(getString(R.string.main_transaction_count, count));
        boolean empty = count == 0 && !Boolean.TRUE.equals(viewModel.getLoading().getValue());
        emptyHistory.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void updateCalendarTitle(long millis) {
        tvSelectedDateTitle.setText(
                getString(R.string.main_calendar_title, DateUtils.formatDate(millis))
        );
    }

    private void renderChart(Map<String, Double> totals) {
        if (totals == null || totals.isEmpty()) {
            pieChart.clear();
            pieChart.setVisibility(View.INVISIBLE);
            emptyReport.setVisibility(View.VISIBLE);
            tvReportTotal.setText(
                    getString(
                            R.string.main_report_total,
                            reportTypeLabel().toLowerCase(Locale.getDefault()),
                            MoneyUtils.formatVnd(0)
                    )
            );
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        double total = 0d;
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            float value = entry.getValue() == null ? 0f : entry.getValue().floatValue();
            entries.add(new PieEntry(value, entry.getKey()));
            total += value;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(chartColors);
        dataSet.setSliceSpace(2f);
        dataSet.setValueTextColor(ContextCompat.getColor(this, R.color.white));
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));

        pieChart.setUsePercentValues(true);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.setHoleRadius(42f);
        pieChart.setTransparentCircleRadius(46f);
        pieChart.setHoleColor(ContextCompat.getColor(this, R.color.surface_card));
        pieChart.setTransparentCircleColor(ContextCompat.getColor(this, R.color.surface_card));
        pieChart.setCenterText(MoneyUtils.formatVnd(total));
        pieChart.setCenterTextColor(ContextCompat.getColor(this, R.color.text_primary));
        pieChart.setCenterTextSize(14f);
        pieChart.getLegend().setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        pieChart.getLegend().setWordWrapEnabled(true);
        pieChart.setVisibility(View.VISIBLE);
        emptyReport.setVisibility(View.GONE);
        pieChart.animateY(400);
        pieChart.invalidate();

        tvReportTotal.setText(
                getString(
                        R.string.main_report_total,
                        reportTypeLabel().toLowerCase(Locale.getDefault()),
                        MoneyUtils.formatVnd(total)
                )
        );
    }

    private String reportTypeLabel() {
        return "INCOME".equals(viewModel.getReportType())
                ? getString(R.string.main_report_income)
                : getString(R.string.main_report_expense);
    }

    private void showBudgetDialog() {
        View content = getLayoutInflater().inflate(R.layout.dialog_budget, null);
        TextInputLayout tilBudget = content.findViewById(R.id.tilBudget);
        TextInputEditText etBudget = content.findViewById(R.id.etBudget);
        if (currentBudget > 0) {
            etBudget.setText(String.format(Locale.US, "%.0f", currentBudget));
            etBudget.setSelection(etBudget.getText().length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.main_budget_dialog_title)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    try {
                        double budget = MoneyUtils.parseAmount(
                                etBudget.getText() == null ? "" : etBudget.getText().toString()
                        );
                        viewModel.setMonthlyBudget(budget);
                        Toast.makeText(this, R.string.main_budget_saved, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } catch (IllegalArgumentException exception) {
                        tilBudget.setError(getString(R.string.main_budget_invalid));
                    }
                }));

        dialog.show();
    }

    @Override
    public void onTransactionClick(TransactionModel transaction) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra("transaction_id", transaction.getTransactionId());
        startActivity(intent);
    }

    @Override
    public void onTransactionDelete(TransactionModel transaction) {
        String category = transaction.getCategory();
        if (category == null || category.trim().isEmpty()) {
            category = getString(R.string.transaction_note_placeholder);
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.main_delete_title)
                .setMessage(getString(R.string.main_delete_message, category))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(
                        R.string.main_delete_confirm,
                        (dialog, which) -> viewModel.deleteTransaction(transaction)
                )
                .show();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null && viewModel.isLoggedIn()) {
            viewModel.start();
            viewModel.refresh();
        }
    }

    @Override
    protected void onDestroy() {
        if (isFinishing() && viewModel != null) {
            viewModel.stop();
        }
        super.onDestroy();
    }
}
