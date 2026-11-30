# Quản Lý Chi Tiêu — Professional Upgrade Plan

> **For agentic workers:** Execute tasks in order. Each task ends with a build/test check and a commit.

**Goal:** Turn the existing Java/Firebase expense app into a reliable daily-use app: secure Firestore rules, correct money math, full CRUD, working reports, settings/logout/export, tests, and a professional repo.

**Architecture:** Keep Java + XML + Firebase (chosen approach A). Add `data/model`, `data/repository`, and `util` layers. Activities stay in the root package for a small, low-risk diff; ViewModels own state and Firestore listeners. Firestore writes that change balances run in transactions. The UI uses Material 3 themes and string/color resources.

**Tech Stack:** Java 11, Android SDK 36/min 24, Firebase Auth + Firestore, MPAndroidChart, Material Components 1.13, JUnit 4, GitHub Actions.

**Spec:** This plan and the approved direction in the conversation.

## Global Constraints

- Do not fill C:. Build outputs live on D: through junctions:
  - `app/build` → `D:\AndroidBuild\QuanLyChiTieu\app`
  - `build` → `D:\AndroidBuild\QuanLyChiTieu\root`
- Use `GRADLE_USER_HOME=D:\AndroidBuild\gradle-home`.
- Keep `applicationId = nts.cntt2.quanlychitieu` so Firebase Auth/Firestore data stays valid.
- Keep Firestore schema: `users/{uid}` and `transactions/{id}` with existing field names.
- Never commit `keystore.properties`, `*.jks`, `.idea`, `local.properties`, or build outputs.
- Vietnamese UI; all user-facing text in `strings.xml`.
- No destructive Firestore rules deployment without verifying unauthenticated access is 403.

## Review Focus

- Money entered with separators/negative/zero values must never crash or corrupt the balance.
- Deleting/editing a transaction must atomically restore/adjust the balance.
- Monthly budget must count only the current month's expenses.
- Firestore listeners must be removed when the screen stops; no duplicate observers.
- Auth expiry / missing user doc must not crash the app.

---

### Task 1: Security + repo hygiene

**Files:** `firestore.rules`, `firebase.json`, `.gitignore`, remove tracked `.idea`.

- [ ] Add owner-only rules for `users` and `transactions`.
- [ ] Add `firebase.json` pointing at `firestore.rules`.
- [ ] `git rm -r --cached .idea`; ignore `/.idea`.
- [ ] Commit.

### Task 2: Money/date/validation/budget core + tests

**Files:** `util/MoneyUtils.java`, `util/DateUtils.java`, `util/ValidationUtils.java`, `util/BudgetCalculator.java`, `util/BudgetSummary.java`, `data/model/*`, tests.

- [ ] Move models to `data/model`.
- [ ] Implement formatting/parsing, date helpers, validation, monthly budget and category totals.
- [ ] Add JUnit tests for each; run `:app:testDebugUnitTest`.
- [ ] Commit.

### Task 3: Repositories + ViewModels

**Files:** `data/repository/AuthRepository.java`, `UserRepository.java`, `TransactionRepository.java`, `RepositoryCallback.java`; `AuthViewModel.java`, `MainViewModel.java`, `AddTransactionViewModel.java`; remove `TransactionViewModel.java`.

- [ ] Auth repository with Vietnamese error mapping, register creates `users/{uid}`, reset password, logout.
- [ ] User repository: observe + update budget/balance.
- [ ] Transaction repository: observe, add/edit/delete inside Firestore transactions; ownership checks; sufficient-balance check.
- [ ] MainViewModel: listeners with start/stop, search/type filters, calendar date, monthly summary, report data, one-time balance reconciliation.
- [ ] AddTransactionViewModel: load for edit, save add/update.
- [ ] Build + unit tests.
- [ ] Commit.

### Task 4: Auth UI

**Files:** `LoginActivity.java`, `RegisterActivity.java`, layouts, strings.

- [ ] Redirect logged-in users to Main.
- [ ] Validation with field errors, loading state, Vietnamese errors.
- [ ] Forgot-password flow.
- [ ] Register creates account + user doc.
- [ ] Commit.

### Task 5: Main screen

**Files:** `MainActivity.java`, `activity_main.xml`, `TransactionAdapter.java`, `item_transaction.xml`, strings/colors.

- [ ] Header with settings button + email.
- [ ] Wallet card: balance, monthly budget progress, correct current-month math.
- [ ] Search + type filter; empty/loading states.
- [ ] History list with date, edit on tap, delete with confirmation.
- [ ] Calendar filter by selected date.
- [ ] Report pie chart for expense/income, current month, with empty state.
- [ ] Bottom navigation preserved.
- [ ] Commit.

### Task 6: Add/Edit transaction

**Files:** `AddTransactionActivity.java`, `activity_add_transaction.xml`, strings.

- [ ] Add mode and edit mode (`transaction_id` extra).
- [ ] Date/time picker; default now.
- [ ] Amount/category validation; loading; success/error.
- [ ] Bottom navigation preserved.
- [ ] Commit.

### Task 7: Settings + CSV export

**Files:** `SettingsActivity.java`, `activity_settings.xml`, `CsvExporter.java`, manifest, strings.

- [ ] Show account email, app version.
- [ ] Logout with confirmation.
- [ ] Password reset email.
- [ ] Export transactions to CSV via `ACTION_CREATE_DOCUMENT`.
- [ ] Commit.

### Task 8: Resources and visual polish

- [ ] Add full `strings.xml`, color palette, Material 3 theme values.
- [ ] Replace hardcoded text/colors in layouts.
- [ ] App label "Quản Lý Chi Tiêu".
- [ ] Commit.

### Task 9: CI, README, license

- [ ] GitHub Actions workflow: unit tests + debug build.
- [ ] README: features, screenshots, architecture, Firebase setup/rules, build/test, release.
- [ ] Add MIT license.
- [ ] Commit.

### Task 10: Build, verify, release, push

- [ ] Unit tests green.
- [ ] Debug build + install on emulator; smoke test add/edit/delete/report/logout.
- [ ] Create release keystore on D:, add signing config, build signed APK, verify.
- [ ] Copy APK to `D:\AndroidBuild\dist`.
- [ ] Capture screenshots for README.
- [ ] Push commits to GitHub; create release if appropriate.
