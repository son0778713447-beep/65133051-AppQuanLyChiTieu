package nts.cntt2.quanlychitieu;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.data.model.UserModel;
import nts.cntt2.quanlychitieu.data.repository.AuthRepository;
import nts.cntt2.quanlychitieu.data.repository.RepositoryCallback;
import nts.cntt2.quanlychitieu.data.repository.TransactionRepository;
import nts.cntt2.quanlychitieu.data.repository.UserRepository;
import nts.cntt2.quanlychitieu.util.BudgetCalculator;
import nts.cntt2.quanlychitieu.util.BudgetSummary;
import nts.cntt2.quanlychitieu.util.DateUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();

    private final MutableLiveData<UserModel> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<TransactionModel>> visibleTransactions = new MutableLiveData<>();
    private final MutableLiveData<List<TransactionModel>> calendarTransactions = new MutableLiveData<>();
    private final MutableLiveData<BudgetSummary> budgetSummary = new MutableLiveData<>();
    private final MutableLiveData<Map<String, Double>> categoryTotals = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private ListenerRegistration userRegistration;
    private ListenerRegistration transactionRegistration;

    private String uid;
    private boolean running;
    private boolean transactionsLoaded;
    private boolean balanceReconciled;

    private UserModel currentUser;
    private List<TransactionModel> allTransactions = new ArrayList<>();
    private String searchQuery = "";
    private String typeFilter = "ALL";
    private String reportType = "EXPENSE";
    private long selectedDate = System.currentTimeMillis();

    public void start() {
        if (running) {
            return;
        }
        FirebaseUser firebaseUser = authRepository.getCurrentUser();
        if (firebaseUser == null) {
            errorMessage.setValue("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
            return;
        }
        uid = firebaseUser.getUid();
        running = true;
        loading.setValue(true);

        userRegistration = userRepository.observeUser(uid, new RepositoryCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel result) {
                currentUser = result;
                userLiveData.postValue(result);
                recompute();
                reconcileBalanceIfReady();
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
                loading.postValue(false);
            }
        });

        transactionRegistration = transactionRepository.observeTransactions(
                uid,
                new RepositoryCallback<List<TransactionModel>>() {
                    @Override
                    public void onSuccess(List<TransactionModel> result) {
                        allTransactions = result == null
                                ? new ArrayList<>()
                                : new ArrayList<>(result);
                        transactionsLoaded = true;
                        loading.postValue(false);
                        recompute();
                        reconcileBalanceIfReady();
                    }

                    @Override
                    public void onError(String message) {
                        errorMessage.postValue(message);
                        loading.postValue(false);
                    }
                }
        );
    }

    public void stop() {
        if (userRegistration != null) {
            userRegistration.remove();
            userRegistration = null;
        }
        if (transactionRegistration != null) {
            transactionRegistration.remove();
            transactionRegistration = null;
        }
        running = false;
    }

    @Override
    protected void onCleared() {
        stop();
        super.onCleared();
    }

    public LiveData<UserModel> getUser() {
        return userLiveData;
    }

    public LiveData<List<TransactionModel>> getVisibleTransactions() {
        return visibleTransactions;
    }

    public LiveData<List<TransactionModel>> getCalendarTransactions() {
        return calendarTransactions;
    }

    public LiveData<BudgetSummary> getBudgetSummary() {
        return budgetSummary;
    }

    public LiveData<Map<String, Double>> getCategoryTotals() {
        return categoryTotals;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public String getUid() {
        return uid;
    }

    public long getSelectedDate() {
        return selectedDate;
    }

    public String getReportType() {
        return reportType;
    }

    public void setSearchQuery(String query) {
        searchQuery = query == null ? "" : query.trim();
        recompute();
    }

    public void setTypeFilter(String filter) {
        typeFilter = filter == null ? "ALL" : filter;
        recompute();
    }

    public void selectDate(long millis) {
        selectedDate = millis;
        recompute();
    }

    public void setReportType(String type) {
        reportType = "INCOME".equals(type) ? "INCOME" : "EXPENSE";
        recompute();
    }

    public void setMonthlyBudget(double budget) {
        if (uid == null) {
            return;
        }
        userRepository.setMonthlyBudget(uid, budget, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
            }

            @Override
            public void onError(String message) {
                errorMessage.postValue(message);
            }
        });
    }

    public void deleteTransaction(TransactionModel transaction) {
        if (uid == null || transaction == null || transaction.getTransactionId() == null) {
            return;
        }
        transactionRepository.deleteTransaction(
                uid,
                transaction.getTransactionId(),
                new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                    }

                    @Override
                    public void onError(String message) {
                        errorMessage.postValue(message);
                    }
                }
        );
    }

    public void clearError() {
        errorMessage.setValue(null);
    }

    private void recompute() {
        long now = System.currentTimeMillis();
        double monthlyBudget = currentUser == null ? 0d : currentUser.getMonthlyBudget();

        budgetSummary.postValue(
                BudgetCalculator.calculate(allTransactions, monthlyBudget, now)
        );
        visibleTransactions.postValue(filterVisible());
        calendarTransactions.postValue(filterByDate(selectedDate));
        categoryTotals.postValue(
                BudgetCalculator.categoryTotals(allTransactions, reportType, now)
        );
    }

    private List<TransactionModel> filterVisible() {
        String query = searchQuery.toLowerCase(Locale.getDefault());
        boolean filterType = !"ALL".equals(typeFilter);
        List<TransactionModel> result = new ArrayList<>();
        for (TransactionModel transaction : allTransactions) {
            if (filterType && !typeFilter.equals(transaction.getType())) {
                continue;
            }
            if (!query.isEmpty()) {
                String category = transaction.getCategory() == null
                        ? ""
                        : transaction.getCategory().toLowerCase(Locale.getDefault());
                String note = transaction.getNote() == null
                        ? ""
                        : transaction.getNote().toLowerCase(Locale.getDefault());
                if (!category.contains(query) && !note.contains(query)) {
                    continue;
                }
            }
            result.add(transaction);
        }
        return result;
    }

    private List<TransactionModel> filterByDate(long millis) {
        List<TransactionModel> result = new ArrayList<>();
        for (TransactionModel transaction : allTransactions) {
            if (transaction.getTimestamp() != null
                    && DateUtils.isSameDay(transaction.getTimestamp().toDate().getTime(), millis)) {
                result.add(transaction);
            }
        }
        Collections.sort(result, (left, right) -> {
            if (left.getTimestamp() == null || right.getTimestamp() == null) {
                return 0;
            }
            return right.getTimestamp().compareTo(left.getTimestamp());
        });
        return result;
    }

    private void reconcileBalanceIfReady() {
        if (balanceReconciled || !transactionsLoaded || currentUser == null || uid == null) {
            return;
        }
        balanceReconciled = true;
        double balance = 0d;
        for (TransactionModel transaction : allTransactions) {
            if (transaction.getTimestamp() == null) {
                continue;
            }
            double amount = Math.abs(transaction.getAmount());
            balance += "INCOME".equals(transaction.getType()) ? amount : -amount;
        }
        if (Math.abs(balance - currentUser.getTotalBalance()) > 0.5) {
            userRepository.setTotalBalance(uid, balance, new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                }

                @Override
                public void onError(String message) {
                    balanceReconciled = false;
                }
            });
        }
    }
}
