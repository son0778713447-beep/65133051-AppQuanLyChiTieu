package nts.cntt2.quanlychitieu;

import android.app.Application;

import java.util.Locale;

public class QuanLyChiTieuApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Locale.setDefault(new Locale("vi", "VN"));
    }
}
