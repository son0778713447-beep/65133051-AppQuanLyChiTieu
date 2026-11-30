package nts.cntt2.quanlychitieu;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import nts.cntt2.quanlychitieu.data.repository.AuthRepository;
import nts.cntt2.quanlychitieu.data.repository.RepositoryCallback;

public class SettingsActivity extends AppCompatActivity {

    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!authRepository.isLoggedIn()) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_settings);

        TextView tvAccountEmail = findViewById(R.id.tvAccountEmail);
        TextView tvVersion = findViewById(R.id.tvVersion);
        tvAccountEmail.setText(authRepository.getCurrentEmail());
        tvVersion.setText(getString(R.string.settings_version, versionName()));

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnResetPassword).setOnClickListener(view -> confirmPasswordReset());
        findViewById(R.id.btnLogout).setOnClickListener(view -> confirmLogout());
    }

    private void confirmPasswordReset() {
        String email = authRepository.getCurrentEmail();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_reset_password)
                .setMessage(getString(R.string.settings_reset_confirm, email))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.auth_send, (dialog, which) -> sendPasswordReset(email))
                .show();
    }

    private void sendPasswordReset(String email) {
        authRepository.sendPasswordResetEmail(email, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                Toast.makeText(
                        SettingsActivity.this,
                        R.string.auth_reset_sent,
                        Toast.LENGTH_LONG
                ).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.settings_logout)
                .setMessage(R.string.settings_logout_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.settings_logout, (dialog, which) -> {
                    authRepository.logout();
                    openLogin();
                })
                .show();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName == null ? "1.0" : info.versionName;
        } catch (PackageManager.NameNotFoundException exception) {
            return "1.0";
        }
    }
}
