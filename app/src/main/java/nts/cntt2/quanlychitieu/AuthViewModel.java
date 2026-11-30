package nts.cntt2.quanlychitieu;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;

import nts.cntt2.quanlychitieu.data.repository.AuthRepository;
import nts.cntt2.quanlychitieu.data.repository.RepositoryCallback;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> authSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> resetEmailSent = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Boolean> getAuthSuccess() {
        return authSuccess;
    }

    public LiveData<Boolean> getResetEmailSent() {
        return resetEmailSent;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public void login(String email, String password) {
        loading.setValue(true);
        authRepository.login(email, password, new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser result) {
                loading.postValue(false);
                authSuccess.postValue(true);
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void register(String email, String password) {
        loading.setValue(true);
        authRepository.register(email, password, new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser result) {
                loading.postValue(false);
                authSuccess.postValue(true);
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void sendPasswordReset(String email) {
        loading.setValue(true);
        authRepository.sendPasswordResetEmail(email, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                loading.postValue(false);
                resetEmailSent.postValue(true);
            }

            @Override
            public void onError(String message) {
                loading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void clearAuthSuccess() {
        authSuccess.setValue(null);
    }

    public void clearResetEmailSent() {
        resetEmailSent.setValue(null);
    }

    public void clearError() {
        errorMessage.setValue(null);
    }
}
