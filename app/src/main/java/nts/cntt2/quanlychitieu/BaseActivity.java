package nts.cntt2.quanlychitieu;

import android.content.Context;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * Applies the Vietnamese locale to every activity, including platform widgets
 * such as CalendarView and AlertDialog that read the context configuration.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration configuration =
                new Configuration(newBase.getResources().getConfiguration());
        configuration.setLocale(new Locale("vi", "VN"));
        super.attachBaseContext(newBase.createConfigurationContext(configuration));
    }
}
