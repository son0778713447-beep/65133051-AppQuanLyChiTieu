package nts.cntt2.quanlychitieu;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseUser;

import nts.cntt2.quanlychitieu.data.model.TransactionModel;
import nts.cntt2.quanlychitieu.data.repository.AuthRepository;
import nts.cntt2.quanlychitieu.data.repository.RepositoryCallback;
import nts.cntt2.quanlychitieu.data.repository.TransactionRepository;
import nts.cntt2.quanlychitieu.util.CsvExporter;
import nts.cntt2.quanlychitieu.util.WindowInsetsUtils;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsActivity extends AppCompatActivity {

    private final AuthRepository authRepository = new AuthRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.CreateDocument("text/csv"),
                    uri -> {
                        if (uri != null) {
                            writeCsv(uri);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!authRepository.isLoggedIn()) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_settings);
        WindowInsetsUtils.apply(this);

        TextView tvAvatar = findViewById(R.id.tvAvatar);
        TextView tvAccountEmail = findViewById(R.id.tvAccountEmail);
        TextView tvVersion = findViewById(R.id.tvVersion);
        String email = authRepository.getCurrentEmail();
        tvAccountEmail.setText(email);
        if (email != null && !email.trim().isEmpty()) {
            tvAvatar.setText(email.substring(0, 1).toUpperCase(Locale.getDefault()));
        }
        tvVersion.setText(getString(R.string.settings_version, versionName()));

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnResetPassword).setOnClickListener(view -> confirmPasswordReset());
        findViewById(R.id.btnExportCsv).setOnClickListener(view -> exportTransactions());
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

    private void exportTransactions() {
        if (authRepository.getCurrentUser() == null) {
            openLogin();
            return;
        }
        String fileName = "quanlychitieu-"
                + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date())
                + ".csv";
        exportLauncher.launch(fileName);
    }

    private void writeCsv(Uri uri) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            openLogin();
            return;
        }

        transactionRepository.getTransactionsOnce(
                user.getUid(),
                new RepositoryCallback<List<TransactionModel>>() {
                    @Override
                    public void onSuccess(List<TransactionModel> result) {
                        if (result == null || result.isEmpty()) {
                            Toast.makeText(
                                    SettingsActivity.this,
                                    R.string.settings_export_empty,
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }
                        ioExecutor.execute(() -> writeToUri(uri, result));
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                SettingsActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    private void writeToUri(Uri uri, List<TransactionModel> transactions) {
        boolean written = false;
        try (OutputStream output = getContentResolver().openOutputStream(uri, "w")) {
            if (output != null) {
                output.write(CsvExporter.UTF8_BOM.getBytes(StandardCharsets.UTF_8));
                output.write(CsvExporter.buildCsv(transactions).getBytes(StandardCharsets.UTF_8));
                output.flush();
                written = true;
            }
        } catch (IOException ignored) {
            written = false;
        }

        final boolean success = written;
        runOnUiThread(() -> {
            if (isFinishing()) {
                return;
            }
            Toast.makeText(
                    SettingsActivity.this,
                    success ? R.string.settings_export_success : R.string.settings_export_error,
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    private void confirmLogout() {        new MaterialAlertDialogBuilder(this)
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

    @Override
    protected void onDestroy() {
        ioExecutor.shutdown();
        super.onDestroy();
    }
}
