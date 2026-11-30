package nts.cntt2.quanlychitieu.util;

import android.content.res.Configuration;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Applies edge-to-edge layout with system-bar and IME padding.
 */
public final class WindowInsetsUtils {

    private WindowInsetsUtils() {
    }

    public static void apply(AppCompatActivity activity) {
        apply(activity, false);
    }

    /**
     * @param padForIme true for screens whose scrollable form must stay above the
     *                  keyboard; false when the keyboard should simply overlay.
     */
    public static void apply(AppCompatActivity activity, boolean padForIme) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);

        View content = activity.findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout()
            );
            int bottom = bars.bottom;
            if (padForIme) {
                Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
                bottom = Math.max(bottom, ime.bottom);
            }
            view.setPadding(bars.left, bars.top, bars.right, bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
                activity.getWindow(),
                activity.getWindow().getDecorView()
        );
        boolean light = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        controller.setAppearanceLightStatusBars(light);
        controller.setAppearanceLightNavigationBars(light);

        ViewCompat.requestApplyInsets(content);
    }
}
