package nts.cntt2.quanlychitieu;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.data.repository.AuthRepository;
import nts.cntt2.quanlychitieu.data.repository.RepositoryCallback;
import nts.cntt2.quanlychitieu.data.repository.TransactionRepository;

public class AddTransactionViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<TransactionModel> editingTransaction = new MutableLiveData<>();

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Boolean> getSaved() {
        return saved;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<TransactionModel> getEditingTransaction() {
        return editingTransaction;
    }

    public void load(String transactionId) {
        if (transactionId == null || transactionId.isEmpty()) {
            return;
        }
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            errorMessage.setValue("Phiên đăng nhập đã hết hạn.");
            return;
        }
        loading.setValue(true);
        transactionRepository.getTransaction(transactionId, new RepositoryCallback<TransactionModel>() {
            @Override
            public void onSuccess(TransactionModel result) {
                loading.postValue(false);
                if (result == null || !user.getUid().equals(result.getUid())) {
                    errorMessage.postValue("Bạn không có quyền sửa giao dịch này.");
                } else {
                    editingTransaction.postValue(result);
                }
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void save(
            String transactionId,
            String type,
            double amount,
            String category,
            String note,
            long timestampMillis
    ) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            errorMessage.setValue("Phiên đăng nhập đã hết hạn.");
            return;
        }
        loading.setValue(true);
        RepositoryCallback<Void> callback = new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loading.postValue(false);
                saved.postValue(true);
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                errorMessage.postValue(message);
            }
        };

        if (transactionId == null || transactionId.isEmpty()) {
            transactionRepository.addTransaction(
                    user.getUid(),
                    type,
                    amount,
                    category,
                    note,
                    timestampMillis,
                    callback
            );
        } else {
            transactionRepository.updateTransaction(
                    user.getUid(),
                    transactionId,
                    type,
                    amount,
                    category,
                    note,
                    timestampMillis,
                    callback
            );
        }
    }

    public void clearError() {
        errorMessage.setValue(null);
    }
}
