# Quản Lý Chi Tiêu

Ứng dụng Android quản lý thu chi cá nhân, dữ liệu được đồng bộ realtime qua Firebase và
chỉ chủ tài khoản mới đọc/ghi được dữ liệu của mình.

[![Android CI](https://github.com/son0778713447-beep/65133051-AppQuanLyChiTieu/actions/workflows/android.yml/badge.svg)](https://github.com/son0778713447-beep/65133051-AppQuanLyChiTieu/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

## Tính năng

- Đăng ký, đăng nhập, quên mật khẩu và đăng xuất.
- Ví hiển thị tổng số dư, thu/chi trong tháng và thanh tiến độ hạn mức tháng.
- Thêm, sửa, xóa giao dịch; chọn ngày giờ bằng DatePicker/TimePicker.
- Số dư và hạn mức được cập nhật **nguyên tử** (Firestore transaction), xóa giao dịch
  tự hoàn lại số dư.
- Tìm kiếm không dấu theo danh mục/ghi chú, lọc theo khoản thu – khoản chi.
- Lịch xem giao dịch theo từng ngày.
- Biểu đồ tròn phân tích thu/chi theo danh mục trong tháng hiện tại.
- Xuất toàn bộ giao dịch ra CSV (UTF-8, mở được bằng Excel).
- Giao diện tiếng Việt, Material 3, tự động sáng/tối theo hệ thống, hỗ trợ xoay màn hình.

## Ảnh chụp màn hình

| Màn hình | Giao diện sáng | Giao diện tối |
|---|---|---|
| Đăng nhập | <img src="docs/screenshots/login-light.png" width="220" alt="Đăng nhập – giao diện sáng"> | <img src="docs/screenshots/login-dark.png" width="220" alt="Đăng nhập – giao diện tối"> |
| Trang chính | <img src="docs/screenshots/main-light.png" width="220" alt="Trang chính – giao diện sáng"> | <img src="docs/screenshots/main-dark.png" width="220" alt="Trang chính – giao diện tối"> |
| Thêm giao dịch | <img src="docs/screenshots/add-light.png" width="220" alt="Thêm giao dịch – giao diện sáng"> | <img src="docs/screenshots/add-dark.png" width="220" alt="Thêm giao dịch – giao diện tối"> |
| Báo cáo | <img src="docs/screenshots/report-light.png" width="220" alt="Báo cáo – giao diện sáng"> | <img src="docs/screenshots/report-dark.png" width="220" alt="Báo cáo – giao diện tối"> |
| Cài đặt | <img src="docs/screenshots/settings-light.png" width="220" alt="Cài đặt – giao diện sáng"> | <img src="docs/screenshots/settings-dark.png" width="220" alt="Cài đặt – giao diện tối"> |

## Video demo và báo cáo

- Video demo ứng dụng: [YouTube](https://youtu.be/ED8yjYk9qbw)
- Báo cáo đồ án: [Thiết kế và xây dựng ứng dụng quản lý chi tiêu (.docx)](https://github.com/user-attachments/files/28636040/Thi.t.k.va.xay.d.ng.ng.d.ng.qu.n.ly.chi.tieu.3.docx)

## Công nghệ

| Thành phần | Lựa chọn |
|---|---|
| Ngôn ngữ | Java 11 |
| UI | XML + Material Components 1.13 (Material 3) |
| Android | minSdk 24, targetSdk 36 |
| Dữ liệu | Firebase Auth + Cloud Firestore |
| Biểu đồ | MPAndroidChart 3.1.0 |
| Kiểm thử | JUnit 4 |
| CI | GitHub Actions |

## Kiến trúc

```
app/src/main/java/nts/cntt2/quanlychitieu/
├── data/model/          # UserModel, TransactionModel (giữ schema Firestore cũ)
├── data/repository/     # AuthRepository, UserRepository, TransactionRepository
├── util/                # MoneyUtils, DateUtils, ValidationUtils, BudgetCalculator,
│                        # TransactionFilter, CsvExporter, AuthFormValidator, WindowInsetsUtils
├── AuthViewModel.java
├── MainViewModel.java
├── AddTransactionViewModel.java
├── QuanLyChiTieuApp.java / BaseActivity.java
├── LoginActivity.java / RegisterActivity.java
├── MainActivity.java
├── AddTransactionActivity.java
└── SettingsActivity.java
```

- Activity chỉ hiển thị và điều hướng; trạng thái nằm trong ViewModel.
- Repository là nơi duy nhất nói chuyện với Firebase.
- Mọi thao tác làm thay đổi số dư chạy trong `runTransaction` để tránh lệch dữ liệu.
- ViewModel gỡ listener trong `onCleared()`; dữ liệu offline lấy từ cache Firestore.

## Firestore

### Mô hình dữ liệu

`users/{uid}`

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `uid` | string | UID Firebase Auth |
| `email` | string | Email đăng nhập |
| `totalBalance` | number | Số dư hiện tại (VND) |
| `monthlyBudget` | number | Hạn mức chi tiêu tháng (VND) |

`transactions/{id}`

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `uid` | string | Chủ sở hữu giao dịch |
| `type` | string | `INCOME` hoặc `EXPENSE` |
| `amount` | number | Số tiền dương (VND) |
| `category` | string | Danh mục |
| `note` | string | Ghi chú |
| `timestamp` | timestamp | Thời điểm giao dịch |

### Quy tắc bảo mật

Quy tắc nằm trong [`firestore.rules`](firestore.rules): mỗi người dùng chỉ đọc/ghi được
`users/{uid}` của mình và các giao dịch có `uid` trùng với UID đăng nhập. Không có quyền
truy cập ẩn danh.

Triển khai bằng một trong hai cách:

```bash
firebase deploy --only firestore:rules
```

hoặc dán nội dung `firestore.rules` vào **Firebase Console → Firestore → Rules → Publish**.

> Sau khi đổi quy tắc, kiểm tra lại rằng truy cập chưa đăng nhập trả về `403`.

## Tải ứng dụng

[Tải APK Quản Lý Chi Tiêu v1.0.0](https://github.com/son0778713447-beep/65133051-AppQuanLyChiTieu/releases/download/v1.0.0/QuanLyChiTieu-v1.0.0.apk)
· [Ghi chú phát hành](https://github.com/son0778713447-beep/65133051-AppQuanLyChiTieu/releases/tag/v1.0.0)

APK đã ký release, hỗ trợ Android 7.0+. SHA-256:
`2AF74B25AD6CA652F5121D6CF3030F6607CDA9A67EFBA6752F82B2D95E5BFB3A`

## Cài đặt và chạy

Yêu cầu: JDK 17+, Android SDK 36.

```bash
git clone https://github.com/son0778713447-beep/65133051-AppQuanLyChiTieu.git
cd 65133051-AppQuanLyChiTieu
```

Project dùng Firebase project `quanlychitieu-f0ca5`. Nếu dùng project riêng:

1. Tạo Firebase project, bật **Authentication → Email/Password** và **Firestore**.
2. Tải `google-services.json` mới thay cho `app/google-services.json`.
3. Đăng `firestore.rules` như mục trên.

Build debug:

```bash
./gradlew :app:assembleDebug
```

APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## Kiểm thử

```bash
./gradlew :app:testDebugUnitTest
```

Bộ test hiện có 57 bài kiểm thử cho tiền tệ, ngày giờ, validate form, ngân sách tháng, lọc giao dịch
và xuất CSV.

Chạy thử trên emulator/điện thoại:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Phát hành bản ký

1. Tạo keystore (không commit file này):

   ```bash
   keytool -genkeypair -v -keystore release.jks -keyalg RSA -keysize 2048 \
     -validity 10000 -alias quanlychitieu
   ```

2. Tạo `keystore.properties` ở thư mục gốc (đã nằm trong `.gitignore`):

   ```properties
   storeFile=release.jks
   storePassword=...
   keyAlias=quanlychitieu
   keyPassword=...
   ```

3. Build:

   ```bash
   ./gradlew :app:assembleRelease
   ```

## Quyền riêng tư

- Không có quảng cáo, không có SDK phân tích hay tracking bên thứ ba.
- Dữ liệu tài chính chỉ lưu trên thiết bị và Firebase project của ứng dụng.
- `android:allowBackup="false"` để tránh sao lưu cache tài chính ra ngoài thiết bị.
- Không đưa mật khẩu/khóa ký vào repository.

## Giấy phép

[MIT](LICENSE)
