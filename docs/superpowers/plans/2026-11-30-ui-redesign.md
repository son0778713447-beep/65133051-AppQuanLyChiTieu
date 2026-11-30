# UI Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign the Java/XML expense app into a polished financial app with automatic light/dark themes, custom vector icons, proper system-bar insets, and preserved Firebase behavior.

**Architecture:** Keep the existing activities, ViewModels, and repositories. Replace hardcoded colors and system icons with a semantic DayNight palette, reusable drawable/style resources, and custom vectors. Each screen keeps its current IDs unless a widget type changes, so Java changes stay small and testable.

**Tech Stack:** Java 11, Android SDK 36/min 24, Material Components 1.13, Firebase Auth/Firestore, MPAndroidChart, JUnit 4.

**Spec:** `docs/superpowers/specs/2026-11-30-ui-redesign-design.md`

## Global Constraints

- Keep `applicationId = nts.cntt2.quanlychitieu` and Firestore paths `users/{uid}`, `transactions/{id}` unchanged.
- Java + XML only; no new UI framework and no bitmap/illustration assets.
- Light and dark modes follow the system automatically; every color used by a screen comes from a semantic color resource with a `values-night` value.
- Vietnamese copy lives in `strings.xml`; no emoji, system icons, or hardcoded colors in redesigned screens.
- Material Components 1.13 / minSdk 24 compatibility.
- Build outputs stay on D: via existing junctions; set `GRADLE_USER_HOME=D:\AndroidBuild\gradle-home`. Never run `gradlew clean`.
- Never commit `keystore.properties`, `*.jks`, `.idea`, `local.properties`, or build outputs.
- Do not delete or overwrite real Firebase data. The test account is `demo@quanlychitieu.vn`.
- Existing 46 unit tests must stay green; add tests for any new pure-Java logic.

## Review Focus

- **System-bar overlap:** on Android 15+ (targetSdk 36) the app draws edge-to-edge; status-bar time must never cover the greeting or form title. Pinned by the inset helper and manual light/dark screenshots in Task 7.
- **Keyboard + category dropdown:** opening the category dropdown while the keyboard is up must remain usable; pinned by the explicit hide-keyboard/show-dropdown handler in Task 5 and the smoke test in Task 7.
- **Empty states:** filtered lists, an empty calendar day, and an empty report must show an intentional icon/title/message, never a blank white area or a hidden chart with stray text. Pinned by Task 3.
- **Dark-mode contrast:** wallet text, chips, nav labels, chart legend/center text, and destructive actions must stay readable. Pinned by Task 1 tokens and Task 7 dark screenshots.
- **Long content:** long email/category/note text and large system font sizes must ellipsize or wrap without pushing amounts or delete buttons off-screen. Pinned by layout ellipsize/weight rules in Tasks 3, 4, and 6.

---

### Task 1: DayNight theme, semantic colors, shared styles, icons, and insets

**Files:**
- Modify: `app/src/main/res/values/colors.xml`
- Create: `app/src/main/res/values-night/colors.xml`
- Create: `app/src/main/res/values/bools.xml`
- Create: `app/src/main/res/values-night/bools.xml`
- Modify: `app/src/main/res/values/themes.xml`
- Create: `app/src/main/res/values/styles.xml`
- Create: `app/src/main/res/color/input_stroke.xml`
- Create: `app/src/main/res/color/nav_item_color.xml`
- Create: `app/src/main/java/nts/cntt2/quanlychitieu/util/WindowInsetsUtils.java`
- Modify: `LoginActivity`, `RegisterActivity`, `MainActivity`, `AddTransactionActivity`, `SettingsActivity`
- Create: `app/src/main/res/drawable/ic_*.xml` vectors listed in Step 3
- Modify: `app/src/main/res/menu/bottom_nav_menu.xml`

**Interfaces:**
- Produces: `WindowInsetsUtils.apply(AppCompatActivity activity)`, called after `setContentView` in every activity.
- Produces color tokens used by every later task: `surface`, `surface_card`, `text_primary`, `text_secondary`, `text_muted`, `divider`, `icon_background`, `input_background`, `brand_primary`, `brand_primary_container`, `on_brand_primary`, `on_brand_primary_container`, `brand_accent`, `on_brand_accent`, `nav_active_bg`, `nav_active_text`, `income_green`, `expense_red`, `income_soft`, `expense_soft`, `wallet_gradient_start/mid/end`, `wallet_text_soft`, `wallet_income_text`, `wallet_expense_text`, `wallet_overlay`, `wallet_status_over_bg`, `wallet_status_over_text`, `budget_progress`, `budget_track`, `avatar_bg`, `on_avatar_bg`, `chart_1..8`.
- Produces drawables used later: `bg_wallet_gradient`, `bg_brand_tile`, `bg_circle_button`, `bg_avatar`, `bg_status_pill`, `bg_status_pill_over`, `bg_icon_circle`, `bg_empty_icon`.
- Produces styles: `Widget.QuanLyChiTieu.TextInputLayout`, `.Dense`, `Widget.QuanLyChiTieu.Button.Primary`, `.Secondary`, `.Text`.
- Produces icons: `ic_wallet`, `ic_add`, `ic_calendar`, `ic_chart`, `ic_settings`, `ic_back`, `ic_delete`, `ic_receipt`, `ic_mail`, `ic_lock`, `ic_password`, `ic_logout`, `ic_download`, `ic_chevron_right`, `ic_search`, `ic_food`, `ic_transport`, `ic_shopping`, `ic_education`, `ic_entertainment`, `ic_health`, `ic_bill`, `ic_salary`, `ic_bonus`, `ic_other`.

- [ ] **Step 1: Replace `values/colors.xml` with light semantic tokens**

Use these exact colors (keep `black`/`white` and all eight chart colors):

```xml
<color name="surface">#F5F7FA</color>
<color name="surface_card">#FFFFFF</color>
<color name="surface_container">#EEF2F7</color>
<color name="text_primary">#1E293B</color>
<color name="text_secondary">#64748B</color>
<color name="text_muted">#94A3B8</color>
<color name="divider">#E2E8F0</color>
<color name="icon_background">#F0F4F8</color>
<color name="input_background">#F8FAFC</color>
<color name="brand_primary">#1A237E</color>
<color name="brand_primary_dark">#0D1359</color>
<color name="brand_primary_container">#E8EAF6</color>
<color name="on_brand_primary_container">#1A237E</color>
<color name="on_brand_primary">#FFFFFF</color>
<color name="brand_accent">#0284C7</color>
<color name="on_brand_accent">#FFFFFF</color>
<color name="brand_gradient_start">#0D1359</color>
<color name="brand_gradient_end">#0284C7</color>
<color name="nav_active_bg">#E0E7FF</color>
<color name="nav_active_text">#1A237E</color>
<color name="income_green">#2E7D32</color>
<color name="expense_red">#C62828</color>
<color name="income_soft">#E8F5E9</color>
<color name="expense_soft">#FFEBEE</color>
<color name="wallet_gradient_start">#14532D</color>
<color name="wallet_gradient_mid">#166534</color>
<color name="wallet_gradient_end">#15803D</color>
<color name="wallet_text_soft">#DCFCE7</color>
<color name="wallet_income_text">#BBF7D0</color>
<color name="wallet_expense_text">#FECACA</color>
<color name="wallet_overlay">#2EFFFFFF</color>
<color name="wallet_status_over_bg">#66B91C1C</color>
<color name="wallet_status_over_text">#FEE2E2</color>
<color name="budget_progress">#FDE68A</color>
<color name="budget_track">#33FFFFFF</color>
<color name="avatar_bg">#E0E7FF</color>
<color name="on_avatar_bg">#1A237E</color>
```

- [ ] **Step 2: Add `values-night/colors.xml` overrides**

```xml
<color name="surface">#0F172A</color>
<color name="surface_card">#1E293B</color>
<color name="surface_container">#243247</color>
<color name="text_primary">#F1F5F9</color>
<color name="text_secondary">#94A3B8</color>
<color name="text_muted">#64748B</color>
<color name="divider">#334155</color>
<color name="icon_background">#273449</color>
<color name="input_background">#111C2E</color>
<color name="brand_primary">#C7D2FE</color>
<color name="brand_primary_dark">#0A0F2E</color>
<color name="brand_primary_container">#312E81</color>
<color name="on_brand_primary_container">#E0E7FF</color>
<color name="on_brand_primary">#1E1B4B</color>
<color name="brand_accent">#38BDF8</color>
<color name="on_brand_accent">#082F49</color>
<color name="brand_gradient_start">#312E81</color>
<color name="brand_gradient_end">#0369A1</color>
<color name="nav_active_bg">#312E81</color>
<color name="nav_active_text">#E0E7FF</color>
<color name="income_green">#4ADE80</color>
<color name="expense_red">#F87171</color>
<color name="income_soft">#14351F</color>
<color name="expense_soft">#3B1A1A</color>
<color name="wallet_gradient_start">#052E16</color>
<color name="wallet_gradient_mid">#064E3B</color>
<color name="wallet_gradient_end">#065F46</color>
<color name="wallet_text_soft">#DCFCE7</color>
<color name="wallet_income_text">#BBF7D0</color>
<color name="wallet_expense_text">#FECACA</color>
<color name="wallet_overlay">#2EFFFFFF</color>
<color name="wallet_status_over_bg">#66B91C1C</color>
<color name="wallet_status_over_text">#FEE2E2</color>
<color name="budget_progress">#FCD34D</color>
<color name="budget_track">#33FFFFFF</color>
<color name="avatar_bg">#312E81</color>
<color name="on_avatar_bg">#E0E7FF</color>
<color name="chart_1">#38BDF8</color>
<color name="chart_2">#FBBF24</color>
<color name="chart_3">#34D399</color>
<color name="chart_4">#F87171</color>
<color name="chart_5">#A78BFA</color>
<color name="chart_6">#F472B6</color>
<color name="chart_7">#2DD4BF</color>
<color name="chart_8">#94A3B8</color>
```

- [ ] **Step 3: Add vectors, shared drawables, and menu icons**

Every vector: `24dp` viewport, `fillColor="#FF000000"` (tinting happens in XML/Java). Create standard Material path data for the icons listed in Interfaces. Create these drawables with semantic colors:

```xml
<!-- bg_wallet_gradient.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <gradient
        android:angle="135"
        android:startColor="@color/wallet_gradient_start"
        android:centerColor="@color/wallet_gradient_mid"
        android:endColor="@color/wallet_gradient_end"
        android:type="linear" />
    <corners android:radius="24dp" />
</shape>
```

- `bg_brand_tile.xml`: gradient `brand_gradient_start` → `brand_gradient_end`, corners `20dp`.
- `bg_circle_button.xml`: oval, solid `surface_card`, 1dp stroke `divider`.
- `bg_avatar.xml`: oval, solid `avatar_bg`.
- `bg_status_pill.xml`: rounded rect, solid `wallet_overlay`, radius `12dp`.
- `bg_status_pill_over.xml`: rounded rect, solid `wallet_status_over_bg`, radius `12dp`.
- `bg_icon_circle.xml`: oval, solid `white` (tinted in adapter).
- `bg_empty_icon.xml`: oval, solid `icon_background`.

Update `menu/bottom_nav_menu.xml` to use `ic_wallet`, `ic_add`, `ic_calendar`, `ic_chart`.

- [ ] **Step 4: Switch theme to DayNight and add styles/selectors**

In `themes.xml`, parent becomes `Theme.Material3.DayNight.NoActionBar`. Set at minimum:

```xml
<item name="colorPrimary">@color/brand_primary</item>
<item name="colorOnPrimary">@color/on_brand_primary</item>
<item name="colorPrimaryContainer">@color/brand_primary_container</item>
<item name="colorOnPrimaryContainer">@color/on_brand_primary_container</item>
<item name="colorSecondary">@color/brand_accent</item>
<item name="colorOnSecondary">@color/on_brand_accent</item>
<item name="colorSecondaryContainer">@color/nav_active_bg</item>
<item name="colorOnSecondaryContainer">@color/nav_active_text</item>
<item name="colorSurface">@color/surface_card</item>
<item name="colorOnSurface">@color/text_primary</item>
<item name="colorSurfaceVariant">@color/surface</item>
<item name="colorOnSurfaceVariant">@color/text_secondary</item>
<item name="colorOutline">@color/divider</item>
<item name="colorError">@color/expense_red</item>
<item name="colorOnError">@color/white</item>
<item name="android:colorAccent">@color/brand_accent</item>
<item name="android:windowBackground">@color/surface</item>
<item name="android:statusBarColor">@color/surface</item>
<item name="android:navigationBarColor">@color/surface</item>
<item name="android:windowLightStatusBar">@bool/light_system_bars</item>
<item name="android:windowLightNavigationBar">@bool/light_system_bars</item>
<item name="android:forceDarkAllowed" tools:targetApi="q">false</item>
```

Add `values/bools.xml` (`true`) and `values-night/bools.xml` (`false`) for `light_system_bars`.

In `styles.xml`, define TextInputLayout and button styles with 16dp corners, `textAllCaps=false`, 54dp primary button, and `@color/input_stroke` / `@color/brand_accent` focus colors. Add `color/input_stroke.xml` (focused `brand_accent`, default `divider`) and `color/nav_item_color.xml` (checked `brand_primary`, default `text_secondary`).

- [ ] **Step 5: Add `WindowInsetsUtils` and call it from all five activities**

Implementation:

```java
public static void apply(AppCompatActivity activity) {
    WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
    View content = activity.findViewById(android.R.id.content);
    ViewCompat.setOnApplyWindowInsetsListener(content, (view, windowInsets) -> {
        Insets bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
        Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
        view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
        return windowInsets;
    });
    WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(
            activity.getWindow(), activity.getWindow().getDecorView());
    boolean light = (activity.getResources().getConfiguration().uiMode
            & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
    controller.setAppearanceLightStatusBars(light);
    controller.setAppearanceLightNavigationBars(light);
    ViewCompat.requestApplyInsets(content);
}
```

Call `WindowInsetsUtils.apply(this);` immediately after each `setContentView(...)` in `LoginActivity`, `RegisterActivity`, `MainActivity`, `AddTransactionActivity`, and `SettingsActivity` (and after the early-return logged-in checks, since those do not call `setContentView`).

- [ ] **Step 6: Build and test**

Run:

```powershell
$env:GRADLE_USER_HOME = "D:\AndroidBuild\gradle-home"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Expected: 46 tests pass and debug build succeeds. Commit:

```bash
git add app/src/main/res app/src/main/java/nts/cntt2/quanlychitieu/util/WindowInsetsUtils.java app/src/main/java/nts/cntt2/quanlychitieu/*.java
git commit -m "style: add DayNight design tokens, icons and inset handling"
```

---

### Task 2: Redesign login and register screens

**Files:**
- Modify: `app/src/main/res/layout/activity_login.xml`
- Modify: `app/src/main/res/layout/activity_register.xml`
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/res/layout/dialog_forgot_password.xml`

**Interfaces:**
- Consumes: theme tokens, input/button styles, `ic_wallet`, `ic_mail`, `ic_lock` from Task 1.
- Preserves IDs: `tilEmail`, `etEmail`, `tilPassword`, `etPassword`, `btnForgotPassword`, `progressLogin`, `btnLogin`, `btnRegister`; register IDs `tilRegisterEmail`, `etRegisterEmail`, `tilRegisterPassword`, `etRegisterPassword`, `tilConfirmPassword`, `etConfirmPassword`, `progressRegister`, `btnRegisterSubmit`, `btnBackToLogin`; dialog `tilResetEmail`, `etResetEmail`.
- Add strings: `auth_brand_tagline` = `Quản lý tiền bạc nhẹ nhàng mỗi ngày`; change `auth_login_title` to `Chào mừng trở lại`; `auth_login_subtitle` to `Đăng nhập để tiếp tục theo dõi chi tiêu.`; `auth_register_title` to `Tạo tài khoản mới`; `auth_register_subtitle` to `Bắt đầu theo dõi thu chi trong vài giây.`

- [ ] **Step 1: Rebuild login layout**

Use a `ScrollView` (`fillViewport=true`, background `surface`) containing a vertical `LinearLayout` with 24dp horizontal padding, 40dp top padding, 32dp bottom. Order:

1. 64dp `ImageView` with `bg_brand_tile`, 16dp padding, `ic_wallet`, white tint.
2. App name `24sp` bold `text_primary`, margin top 16.
3. Tagline `13sp` `text_secondary`, centered.
4. `MaterialCardView` (`surface_card`, 24dp corner, 0 elevation, 1dp `divider` stroke, margin top 28) with 20dp padding:
   - `auth_login_title` 22sp bold `text_primary`.
   - `auth_login_subtitle` 13sp `text_secondary`.
   - Email/password `TextInputLayout`s using the shared style, custom start icons, `autofillHints`, `imeOptions=next/done`.
   - `btnForgotPassword` text-button aligned end, `brand_primary`.
   - `progressLogin` + `btnLogin` using the primary button style.
5. `btnRegister` text-button below the card, centered, `brand_primary`.

No system drawables, no hardcoded white, no vertical spacer that causes content to jump when the keyboard opens.

- [ ] **Step 2: Rebuild register layout with the same visual language**

Same brand header and card treatment. Card contains `auth_register_title`/subtitle, three shared-style inputs (email, password, confirm), `progressRegister`, and a full-width submit button. Put `btnBackToLogin` below the card.

- [ ] **Step 3: Update the forgot-password dialog**

Use `@color/input_background`, shared corner radius, custom `ic_mail`, and semantic text colors. Keep `tilResetEmail`/`etResetEmail`.

- [ ] **Step 4: Build and commit**

Run `.\gradlew.bat :app:assembleDebug`; expected BUILD SUCCESSFUL. Commit:

```bash
git add app/src/main/res/layout/activity_login.xml app/src/main/res/layout/activity_register.xml app/src/main/res/layout/dialog_forgot_password.xml app/src/main/res/values/strings.xml
git commit -m "style: redesign authentication screens"
```

---

### Task 3: Redesign the wallet shell, empty states, calendar and report

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml`
- Create: `app/src/main/res/layout/view_empty_state.xml`
- Modify: `app/src/main/java/nts/cntt2/quanlychitieu/MainActivity.java`
- Modify: `app/src/main/res/values/strings.xml`

**Interfaces:**
- Consumes: all Task 1 tokens/drawables, custom icons.
- Preserves IDs: `lnMainContent`, `tvUserEmail`, `btnSettings`, `cardWallet`, `tvBalance`, `tvMonthlyIncome`, `tvMonthlyExpense`, `pbBudget`, `tvBudgetDisplay`, `tvBudgetStatus`, `tilSearch`, `etSearch`, `chipGroupType`, `chipAll`, `chipIncome`, `chipExpense`, `tvHistoryTitle`, `tvHistoryCount`, `rvTransactions`, `progressMain`, `layoutCalendarView`, `calendarView`, `tvSelectedDateTitle`, `rvCalendarTransactions`, `layoutReportView`, `toggleReport`, `btnReportExpense`, `btnReportIncome`, `tvReportTotal`, `pieChart`, `bottomNavigation`.
- Replaces empty TextViews with included roots `emptyHistory`, `emptyCalendar`, `emptyReport`; the included layout exposes child IDs `ivEmptyIcon`, `tvEmptyTitle`, `tvEmptyMessage`.
- Produces `MainActivity.bindEmptyState(View, int, int, int)` and `MainActivity.applyBudgetState(boolean over, int progressColorRes)`.

- [ ] **Step 1: Rebuild the main shell**

- Header: `surface` background, 20dp start / 16dp end padding, 16dp top; greeting 13sp `text_secondary`, email 17sp bold `text_primary` with single-line ellipsize. Settings: 44dp `ImageButton`, `bg_circle_button`, `ic_settings`, tint `brand_primary`, foreground borderless ripple.
- Wallet: replace `CardView` with a `FrameLayout` `cardWallet` using `bg_wallet_gradient`, 24dp margins, 6dp elevation, 22dp padding. Inside:
  - "TỔNG SỐ DƯ HIỆN TẠI" 12sp bold `wallet_text_soft` with a small wallet icon at the end.
  - `tvBalance` 32sp bold white.
  - Two columns: `main_income_label` (`THU THÁNG NÀY`) + `tvMonthlyIncome` in `wallet_income_text`; `main_expense_label` (`CHI THÁNG NÀY`) + `tvMonthlyExpense` in `wallet_expense_text`. Values are 15sp bold.
  - `pbBudget` 8dp, `progressTint=budget_progress`, `progressBackgroundTint=budget_track`.
  - `tvBudgetDisplay` 12sp `wallet_text_soft`, clickable.
  - `tvBudgetStatus` `wrap_content`, 12sp bold, `bg_status_pill`, padding 12dp/8dp.
- Search: shared dense input style, `surface_card` box, `ic_search`, 20dp margins, 16dp corners.
- Chips: keep Material3 filter chips with theme-driven indigo selection; horizontal padding 20dp.
- History header and list margins 20dp. List cards will provide spacing in Task 4.
- Bottom navigation: background `surface_card`, elevation 8dp, `itemIconTint` and `itemTextColor` = `@color/nav_item_color`, label visibility labeled, custom menu from Task 1.

- [ ] **Step 2: Add and include `view_empty_state.xml`**

Create a centered vertical layout with 32dp padding: 76dp `bg_empty_icon` circle containing a 34dp `ivEmptyIcon` tinted `brand_primary`; 16sp bold `tvEmptyTitle`; 13sp `tvEmptyMessage` (max 3 lines, centered, `text_secondary`). Include it in the three content areas with root IDs and set the icon/title/message from Java:

- History: `ic_receipt`, `main_empty_title`, `main_empty_message`.
- Calendar: `ic_calendar`, `main_empty_calendar_title`, `main_empty_calendar_message`.
- Report: `ic_chart`, `main_empty_report_title`, `main_empty_report_message`.

Add the six strings, replacing the old one-line empty strings.

- [ ] **Step 3: Update `MainActivity` for the new visuals**

- Change `CardView cardWallet` to `View cardWallet`; remove `CardView` import.
- In `renderBudget`, set `tvMonthlyIncome`/`tvMonthlyExpense` to the formatted amount only (labels are now in layout). On over-budget, use `bg_status_pill_over` and `wallet_status_over_text`; otherwise `bg_status_pill` and `wallet_text_soft`. Set progress tint to `expense_red` when over, `budget_progress` when under/unset. Delete the card-color changer.
- Replace `tvEmptyHistory`/`tvEmptyCalendar`/`tvReportEmpty` visibility with `emptyHistory`/`emptyCalendar`/`emptyReport`.
- In `renderChart`, set `pieChart.setHoleColor(surface_card)`, `setCenterTextColor(text_primary)`, `setTransparentCircleColor(surface_card)`, legend text color `text_primary`, entry labels off, and hide the chart when empty.
- Keep all search, filter, calendar, report, delete, budget, and navigation logic unchanged.

- [ ] **Step 4: Build and commit**

Run `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug`; expected 46 tests pass. Commit:

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/res/layout/view_empty_state.xml app/src/main/res/values/strings.xml app/src/main/java/nts/cntt2/quanlychitieu/MainActivity.java
git commit -m "style: redesign wallet, calendar and report screens"
```

---

### Task 4: Transaction row with category icons and testable mapping

**Files:**
- Modify: `app/src/main/res/layout/item_transaction.xml`
- Modify: `app/src/main/java/nts/cntt2/quanlychitieu/TransactionAdapter.java`
- Create: `app/src/main/java/nts/cntt2/quanlychitieu/util/CategoryIcons.java`
- Create: `app/src/test/java/nts/cntt2/quanlychitieu/util/CategoryIconsTest.java`

**Interfaces:**
- Produces: `public static int CategoryIcons.iconResFor(String category)`.
- Preserves row IDs `tvItemCategory`, `tvItemNote`, `tvItemDate`, `tvItemAmount`, `btnDelete`; replaces `tvItemIcon` with `ivItemIcon` (`ImageView`).

- [ ] **Step 1: Write the failing icon-mapping test**

In `CategoryIconsTest`, assert:

```java
assertEquals(R.drawable.ic_food, CategoryIcons.iconResFor("Ăn uống"));
assertEquals(R.drawable.ic_transport, CategoryIcons.iconResFor("Đi lại"));
assertEquals(R.drawable.ic_shopping, CategoryIcons.iconResFor("Mua sắm"));
assertEquals(R.drawable.ic_education, CategoryIcons.iconResFor("Tiền học"));
assertEquals(R.drawable.ic_entertainment, CategoryIcons.iconResFor("Giải trí"));
assertEquals(R.drawable.ic_health, CategoryIcons.iconResFor("Sức khỏe"));
assertEquals(R.drawable.ic_bill, CategoryIcons.iconResFor("Hóa đơn"));
assertEquals(R.drawable.ic_salary, CategoryIcons.iconResFor("Lương"));
assertEquals(R.drawable.ic_bonus, CategoryIcons.iconResFor("Thưởng"));
assertEquals(R.drawable.ic_other, CategoryIcons.iconResFor("Khác"));
assertEquals(R.drawable.ic_other, CategoryIcons.iconResFor(null));
```

Run `:app:testDebugUnitTest --tests "*CategoryIconsTest"`; expected FAIL because the class does not exist.

- [ ] **Step 2: Implement `CategoryIcons`**

Normalize with `Locale.ROOT` and `toLowerCase`, match with `contains`: `ăn`/`uống` → food, `đi lại` → transport, `mua sắm` → shopping, `học` → education, `giải trí` → entertainment, `sức khỏe` → health, `hóa đơn` → bill, `lương` → salary, `thưởng` → bonus, otherwise other. Null/blank → other.

- [ ] **Step 3: Rebuild the row layout**

Use a `MaterialCardView`: `surface_card`, 16dp corner, 1dp `divider` stroke, 0 elevation, 8dp vertical margins. Content: 42dp `ivItemIcon` with `bg_icon_circle`, 9dp padding; category 15sp bold single-line ellipsize; note 12sp `text_secondary` single-line ellipsize; date 11sp `text_muted`; amount 15sp bold end; 36dp `btnDelete` with `ic_delete`, tint `text_muted`, borderless ripple. Keep the text block weighted so amounts never get pushed off-screen.

- [ ] **Step 4: Update `TransactionAdapter`**

Set `ivItemIcon` via `CategoryIcons.iconResFor(category)`, tint `income_green`/`expense_red`, and set `backgroundTintList` to `income_soft`/`expense_soft`. Keep signed amounts and all click/delete listeners unchanged.

- [ ] **Step 5: Run tests and commit**

Run `:app:testDebugUnitTest`; expected 57 tests, 0 failures (46 + 11). Commit:

```bash
git add app/src/main/res/layout/item_transaction.xml app/src/main/java/nts/cntt2/quanlychitieu/TransactionAdapter.java app/src/main/java/nts/cntt2/quanlychitieu/util/CategoryIcons.java app/src/test/java/nts/cntt2/quanlychitieu/util/CategoryIconsTest.java
git commit -m "style: add category icons to transaction rows"
```

---

### Task 5: Redesign add/edit form and fix keyboard/dropdown behavior

**Files:**
- Modify: `app/src/main/res/layout/activity_add_transaction.xml`
- Modify: `app/src/main/java/nts/cntt2/quanlychitieu/AddTransactionActivity.java`
- Modify: `app/src/main/res/values/strings.xml`

**Interfaces:**
- Replaces `rgType`/`rbExpense`/`rbIncome` with `toggleType`, `btnTypeExpense`, `btnTypeIncome`.
- Preserves: `btnBack`, `tvFormTitle`, `tilAmount`, `etAmount`, `tilCategory`, `etCategory`, `tilNote`, `etNote`, `btnPickDate`, `btnPickTime`, `progressSave`, `btnSave`, `bottomNavigation`.
- Produces `AddTransactionActivity.hideKeyboard()`.

- [ ] **Step 1: Rebuild the form layout**

- Header: 44dp `ic_back` circle button, title 22sp bold `text_primary`.
- Replace the radio group with `MaterialButtonToggleGroup` `toggleType`, full width, `singleSelection`, `selectionRequired`, checked `btnTypeExpense`. Two outlined buttons with weight 1, 48dp height, `textAllCaps=false`, 14dp corners, 8dp gap via margins.
- Wrap amount/category/note/date-time fields in a `MaterialCardView` (`surface_card`, 24dp corner, `divider` stroke, 0 elevation, 20dp padding).
- Amount uses shared input style with `app:prefixText="₫"` and hint `Số tiền`.
- Category uses exposed-dropdown style with shared input background and start icon `ic_receipt`.
- Note uses shared input style, 3-line max.
- Date/time remain two outlined buttons with `ic_calendar` and custom clock/receipt icon, 12dp corners.
- `progressSave` + full-width primary `btnSave` below the card.
- Bottom nav: `surface_card`, `nav_item_color`, custom menu.

- [ ] **Step 2: Update Java**

- Replace `RadioButton rbIncome/rbExpense` with `MaterialButtonToggleGroup toggleType`; bind `btnTypeExpense/btnTypeIncome`.
- `populate` checks `btnTypeIncome` for income, otherwise `btnTypeExpense`.
- `saveTransaction` reads `toggleType.getCheckedButtonId() == R.id.btnTypeIncome`.
- Add `etCategory.setOnClickListener` that calls `hideKeyboard()` then `etCategory.showDropDown()`. `hideKeyboard` uses `InputMethodManager` from `getSystemService(INPUT_METHOD_SERVICE)` and hides `getCurrentFocus()`.

- [ ] **Step 3: Update copy and build**

Change `add_amount` to `Số tiền`, keep the category/note strings. Run `:app:testDebugUnitTest :app:assembleDebug`; expected 57 tests pass. Commit:

```bash
git add app/src/main/res/layout/activity_add_transaction.xml app/src/main/java/nts/cntt2/quanlychitieu/AddTransactionActivity.java app/src/main/res/values/strings.xml
git commit -m "style: redesign transaction form and fix category dropdown"
```

---

### Task 6: Redesign settings as grouped action rows

**Files:**
- Modify: `app/src/main/res/layout/activity_settings.xml`
- Modify: `app/src/main/java/nts/cntt2/quanlychitieu/SettingsActivity.java`
- Modify: `app/src/main/res/values/strings.xml`

**Interfaces:**
- Preserves IDs `btnBack`, `tvAccountEmail`, `btnResetPassword`, `btnExportCsv`, `btnLogout`, `tvVersion`; adds `tvAvatar`.
- Adds strings `settings_account_label` = `TÀI KHOẢN`, `settings_options_label` = `TÙY CHỌN`, `settings_reset_subtitle` = `Gửi liên kết đặt lại qua email`, `settings_export_subtitle` = `Lưu toàn bộ giao dịch ra tệp CSV`, `settings_logout_subtitle` = `Đăng xuất khỏi thiết bị này`.

- [ ] **Step 1: Rebuild the layout**

Header with circular back button and 20sp bold title. Put content in a `ScrollView`/vertical layout with 20dp padding:

- Account `MaterialCardView` (`surface_card`, 24dp corner, `divider` stroke): 52dp `tvAvatar` circle (`bg_avatar`, `on_avatar_bg`, 20sp bold, centered) + label/email. Email 15sp bold, single-line ellipsize.
- `settings_options_label` section label.
- Actions card with three clickable rows. Each row: 40dp icon circle (`icon_background`) + title 15sp `text_primary` + subtitle 12sp `text_secondary` + `ic_chevron_right`; 16dp horizontal/14dp vertical padding, min height 64dp, `?attr/selectableItemBackground`, divider 1dp `divider` inset 68dp between rows. Icons: `ic_password`, `ic_download`, `ic_logout`.
- Logout row uses `expense_red` for icon/title and no subtitle ellipsize.
- Version at the bottom, 12sp `text_muted`.

- [ ] **Step 2: Update Java**

Read the email once, set `tvAccountEmail`, and set `tvAvatar` to the first character uppercased with `Locale.getDefault()`; leave it blank when the email is empty. Keep all existing listeners unchanged.

- [ ] **Step 3: Build and commit**

Run `:app:assembleDebug`; expected BUILD SUCCESSFUL. Commit:

```bash
git add app/src/main/res/layout/activity_settings.xml app/src/main/java/nts/cntt2/quanlychitieu/SettingsActivity.java app/src/main/res/values/strings.xml
git commit -m "style: redesign settings screen"
```

---

### Task 7: Verify light/dark UI, smoke test, screenshots, and release APK

**Files:**
- Modify: `README.md`
- Add: `docs/screenshots/login-light.png`, `login-dark.png`, `main-light.png`, `main-dark.png`, `add-light.png`, `add-dark.png`, `report-light.png`, `report-dark.png`, `settings-light.png`, `settings-dark.png`
- Modify: `docs/superpowers/specs/2026-11-30-ui-redesign-design.md` only if an implemented detail differs from the spec.

**Interfaces:**
- Consumes all previous tasks.
- Produces final signed release at `D:\AndroidBuild\dist\QuanLyChiTieu-v1.0.0.apk`.

- [ ] **Step 1: Run the full local verification**

```powershell
$env:GRADLE_USER_HOME = "D:\AndroidBuild\gradle-home"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
```

Expected: 57 tests, 0 failures; debug and release builds succeed.

- [ ] **Step 2: Install and smoke test on the emulator**

With the Pixel emulator running:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb install -r app\build\outputs\apk\release\app-release.apk
```

Verify in light and dark (`adb shell cmd uimode night no|yes`):

1. Login screen: no status-bar overlap, keyboard does not hide the primary button, forgot-password dialog readable.
2. Main: wallet labels, progress, status pill, search, chips, list, empty state, settings button.
3. Add: segmented control, amount prefix, category dropdown opens with keyboard hidden, date/time pickers, save.
4. Edit/delete one test transaction; report toggle and chart legend; calendar empty state.
5. Settings: avatar, rows, export CSV, logout. Re-login and confirm data persisted.

- [ ] **Step 3: Capture screenshots in both modes**

Use a 1080x1920 Pixel emulator and the test account. Capture login, main, add, report, and settings in light and dark, naming exactly as listed above. Verify no clipped Vietnamese diacritics and no overlapping system bars. Replace the old `docs/screenshots/login.png`, `main.png`, `add.png` references in README with the new light/dark table.

- [ ] **Step 4: Verify the signed APK**

```powershell
$apksigner = "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.1.0\apksigner.bat"
& $apksigner verify --print-certs app\build\outputs\apk\release\app-release.apk
Get-FileHash app\build\outputs\apk\release\app-release.apk -Algorithm SHA256
Copy-Item app\build\outputs\apk\release\app-release.apk D:\AndroidBuild\dist\QuanLyChiTieu-v1.0.0.apk -Force
```

Expected certificate SHA-1: `30029ed0e0a87b2985f6652ae8e2a61e3426697f`.

- [ ] **Step 5: Commit, push, and report pending console actions**

```bash
git add README.md docs/screenshots docs/superpowers/specs app
git commit -m "style: redesign app with light and dark themes"
git push origin main
```

Do not delete the Firebase test account until the user has reviewed the screenshots. Report that the user must republish `firestore.rules` (delete rule) and restrict the API key to release SHA-1 `30029ed0e0a87b2985f6652ae8e2a61e3426697f`.

---

## Self-Review

- **Spec coverage:** DayNight theme, night palette, typography/spacing, custom vectors, auth, wallet, transactions, add form, calendar, report, settings, empty/loading states, and light/dark screenshots all have tasks.
- **Type consistency:** `cardWallet` becomes `View`; `ivItemIcon` replaces `tvItemIcon`; `toggleType` replaces the radio group; all Java changes are named in the task that owns them.
- **Review Focus coverage:** insets (Task 1/7), keyboard/dropdown (Task 5/7), empty states (Task 3), dark contrast (Tasks 1/7), long text (Tasks 3/4/6).
- **Proportion:** the plan defines only decisions the implementer cannot infer; layout bodies are described by IDs and design values, not transcribed.
