package nts.cntt2.quanlychitieu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import nts.cntt2.quanlychitieu.util.AuthFormValidator;
import nts.cntt2.quanlychitieu.util.WindowInsetsUtils;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilRegisterEmail;
    private TextInputLayout tilRegisterPassword;
    private TextInputLayout tilConfirmPassword;
    private TextInputEditText etRegisterEmail;
    private TextInputEditText etRegisterPassword;
    private TextInputEditText etConfirmPassword;
    private MaterialButton btnRegisterSubmit;
    private ProgressBar progressRegister;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        if (authViewModel.isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_register);
        WindowInsetsUtils.apply(this);

        tilRegisterEmail = findViewById(R.id.tilRegisterEmail);
        tilRegisterPassword = findViewById(R.id.tilRegisterPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        progressRegister = findViewById(R.id.progressRegister);

        observeViewModel();

        btnRegisterSubmit.setOnClickListener(view -> attemptRegister());
        findViewById(R.id.btnBackToLogin).setOnClickListener(view -> finish());
    }

    private void observeViewModel() {
        authViewModel.getLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressRegister.setVisibility(busy ? View.VISIBLE : View.GONE);
            btnRegisterSubmit.setEnabled(!busy);
        });

        authViewModel.getAuthSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                authViewModel.clearAuthSuccess();
                Toast.makeText(this, R.string.auth_register_success, Toast.LENGTH_SHORT).show();
                openMain();
            }
        });

        authViewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                authViewModel.clearError();
            }
        });
    }

    private void attemptRegister() {
        String email = textOf(etRegisterEmail);
        String password = textOf(etRegisterPassword);
        String confirmPassword = textOf(etConfirmPassword);

        AuthFormValidator.Result result =
                AuthFormValidator.validateRegister(email, password, confirmPassword);
        showFieldError(tilRegisterEmail, result.emailError);
        showFieldError(tilRegisterPassword, result.passwordError);
        showFieldError(tilConfirmPassword, result.confirmPasswordError);
        if (!result.isValid()) {
            return;
        }

        authViewModel.register(result.email, password);
    }

    private void showFieldError(TextInputLayout inputLayout, AuthFormValidator.FieldError error) {
        if (error == null) {
            inputLayout.setError(null);
            return;
        }
        switch (error) {
            case INVALID_EMAIL:
                inputLayout.setError(getString(R.string.error_invalid_email));
                break;
            case PASSWORD_TOO_SHORT:
                inputLayout.setError(getString(R.string.error_password_short));
                break;
            case PASSWORD_MISMATCH:
                inputLayout.setError(getString(R.string.error_password_mismatch));
                break;
            case REQUIRED:
            default:
                inputLayout.setError(getString(R.string.error_required));
                break;
        }
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
