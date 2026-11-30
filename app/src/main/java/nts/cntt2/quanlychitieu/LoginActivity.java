package nts.cntt2.quanlychitieu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import nts.cntt2.quanlychitieu.util.AuthFormValidator;
import nts.cntt2.quanlychitieu.util.WindowInsetsUtils;

public class LoginActivity extends BaseActivity {

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private MaterialButton btnRegister;
    private ProgressBar progressLogin;
    private ScrollView scrollLogin;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        if (authViewModel.isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);
        WindowInsetsUtils.apply(this, true);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        progressLogin = findViewById(R.id.progressLogin);
        scrollLogin = findViewById(R.id.scrollLogin);

        View.OnFocusChangeListener keepLoginVisible = (view, hasFocus) -> {
            if (hasFocus) {
                scrollLogin.postDelayed(this::revealLoginButton, 400);
            }
        };
        etEmail.setOnFocusChangeListener(keepLoginVisible);
        etPassword.setOnFocusChangeListener(keepLoginVisible);
        etPassword.setOnEditorActionListener((view, actionId, event) -> {
            attemptLogin();
            return true;
        });
        scrollLogin.addOnLayoutChangeListener(
                (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    if (bottom - top < oldBottom - oldTop) {
                        view.postDelayed(this::revealLoginButton, 500);
                    }
                });

        observeViewModel();

        btnLogin.setOnClickListener(view -> attemptLogin());
        btnRegister.setOnClickListener(view -> startActivity(
                new Intent(LoginActivity.this, RegisterActivity.class)
        ));
        findViewById(R.id.btnForgotPassword).setOnClickListener(view -> showForgotPasswordDialog());
    }

    private void observeViewModel() {
        authViewModel.getLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressLogin.setVisibility(busy ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!busy);
            btnRegister.setEnabled(!busy);
        });

        authViewModel.getAuthSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                authViewModel.clearAuthSuccess();
                openMain();
            }
        });

        authViewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                authViewModel.clearError();
            }
        });

        authViewModel.getResetEmailSent().observe(this, sent -> {
            if (Boolean.TRUE.equals(sent)) {
                authViewModel.clearResetEmailSent();
                Toast.makeText(this, R.string.auth_reset_sent, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = textOf(etEmail);
        String password = textOf(etPassword);

        AuthFormValidator.Result result = AuthFormValidator.validateLogin(email, password);
        showFieldError(tilEmail, result.emailError);
        showFieldError(tilPassword, result.passwordError);
        if (!result.isValid()) {
            return;
        }

        authViewModel.login(result.email, password);
    }

    private void showForgotPasswordDialog() {
        View content = getLayoutInflater().inflate(R.layout.dialog_forgot_password, null);
        TextInputLayout tilResetEmail = content.findViewById(R.id.tilResetEmail);
        TextInputEditText etResetEmail = content.findViewById(R.id.etResetEmail);
        etResetEmail.setText(textOf(etEmail));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.auth_reset_title)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.auth_send, null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    AuthFormValidator.Result result =
                            AuthFormValidator.validateReset(textOf(etResetEmail));
                    showFieldError(tilResetEmail, result.emailError);
                    if (!result.isValid()) {
                        return;
                    }
                    authViewModel.sendPasswordReset(result.email);
                    dialog.dismiss();
                }));

        dialog.show();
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

    /**
     * Keeps the primary button above the keyboard. The root layout is padded by the
     * IME inset, which shrinks this ScrollView; scrolling to the button makes it
     * reachable without dismissing the keyboard.
     */
    private void revealLoginButton() {
        int margin = Math.round(16 * getResources().getDisplayMetrics().density);
        int target = bottomInScrollContent(btnLogin) + margin - scrollLogin.getHeight();
        scrollLogin.scrollTo(0, Math.max(0, target));
    }

    private int bottomInScrollContent(View view) {
        int bottom = view.getBottom();
        View content = scrollLogin.getChildAt(0);
        android.view.ViewParent parent = view.getParent();
        while (parent instanceof View && parent != content) {
            bottom += ((View) parent).getTop();
            parent = parent.getParent();
        }
        return bottom;
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
