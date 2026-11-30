# Thiết kế giao diện — Quản Lý Chi Tiêu

**Ngày:** 2026-11-30
**Trạng thái:** đã chốt hướng (người dùng chọn light + dark theo hệ thống)

## Mục tiêu

Đưa giao diện từ mức "app mẫu" lên mức một ứng dụng tài chính cá nhân chuyên nghiệp:
nhất quán, dễ đọc khi dùng hằng ngày, tự động sáng/tối theo hệ thống, và tạo cảm giác
đáng tin cậy cho dữ liệu tiền bạc.

## Không nằm trong phạm vi

- Không thêm tính năng mới ngoài giao diện.
- Không đổi luồng điều hướng, schema Firestore hay `applicationId`.
- Không dùng ảnh bitmap/illustration bên ngoài; chỉ vector nội bộ.

## Ràng buộc

- Java + XML, Material Components 1.13, minSdk 24.
- Giữ nguyên ID quan trọng để giảm rủi ro logic (`tvBalance`, `etAmount`, ...).
- Mọi màu đi qua tài nguyên ngữ nghĩa, có bản `values-night`.
- Không hardcode màu trong layout/Java; icon dùng vector tint theo theme.

## Hướng đã chọn

**Cả light và dark, theo cài đặt hệ thống.** Dùng lại Material 3 DayNight; bảng màu
ngữ nghĩa (`surface`, `surface_card`, `text_primary`, `text_secondary`, `divider`,
`brand_primary`, `text_heading`, `income_green`, `expense_red`, ...). Ban đêm override
các màu này; layout không cần biết đang ở chế độ nào.

Các phương án đã cân nhắc:

1. **Chỉ light, tối giản** — nhanh, ít rủi ro, nhưng không đáp ứng yêu cầu "cả hai".
2. **Chỉ dark, cao cấp** — đẹp nhưng khó đọc ngoài trời và phải làm lại toàn bộ màu.
3. **DayNight + semantic colors (chọn)** — chi phí trung bình, kết quả chuyên nghiệp,
   tự động đổi theo hệ thống.

## Hệ thống thiết kế

- **Màu:** nền sáng `#F5F7FA` / tối `#0F172A`; thẻ `#FFFFFF` / `#1E293B`;
  chữ chính `#1E293B` / `#F1F5F9`; nhấn indigo `#1A237E` / `#C7D2FE`;
  thu `#2E7D32` / `#4ADE80`; chi `#C62828` / `#F87171`.
- **Bo góc:** 24dp cho thẻ lớn, 16dp cho ô nhập/nút, 12dp cho item.
- **Khoảng cách:** lưới 4dp, lề ngang 20dp; tiêu đề màn hình 22sp, số dư 32sp.
- **Icon:** bộ vector Material tự thêm (`ic_wallet`, `ic_add`, `ic_calendar`,
  `ic_chart`, `ic_settings`, `ic_back`, `ic_trash`, `ic_receipt`, icon danh mục).
  Không dùng emoji hay icon hệ thống trong điều hướng.
- **Bottom navigation:** icon + nhãn, pill chọn màu `secondaryContainer`
  (indigo nhạt ban ngày, indigo đậm ban đêm).
- **Trạng thái:** loading/empty có icon + tiêu đề + mô tả; không để màn hình trắng.

## Thay đổi từng màn hình

### Đăng nhập / Đăng ký
- Logo dạng ô bo tròn chứa icon ví, tiêu đề thương hiệu, phụ đề.
- Form đặt trong thẻ trắng/tối bo 24dp, ô nhập Material 3.
- Nút đăng nhập đầy đủ, liên kết quên mật khẩu/đăng ký rõ ràng.

### Ví (màn hình chính)
- Header: lời chào + email, nút cài đặt hình tròn.
- Thẻ ví dùng gradient xanh, số dư lớn, hai cột thu/chi trong tháng,
  thanh ngân sách + phần trăm, trạng thái còn/vượt hạn mức dạng pill.
- Thanh tìm kiếm + chip lọc gọn; danh sách giao dịch dùng icon danh mục tròn,
  số tiền căn phải, nút xóa nhẹ nhàng.
- Empty state có icon hoá đơn + hướng dẫn.

### Thêm / sửa giao dịch
- Chuyển radio thô thành segmented control Chi tiêu | Thu nhập.
- Ô số tiền có tiền tố `₫`, danh mục dropdown, ghi chú.
- Ngày/giờ dạng hai nút outlined; nút lưu nổi bật.

### Lịch
- Bọc lịch trong thẻ, tiêu đề ngày rõ, empty state riêng.

### Báo cáo
- Toggle Khoản chi | Khoản thu, tổng tháng, biểu đồ tròn, empty state có icon.

### Cài đặt
- Thẻ tài khoản có avatar chữ cái, email.
- Danh sách hành động dạng row (Đặt lại mật khẩu, Xuất CSV, Đăng xuất đỏ),
  có icon và chevron; phiên bản ở cuối.

## Kiểm chứng

- `:app:testDebugUnitTest` và `:app:assembleDebug`/`assembleRelease` xanh.
- Chụp màn hình emulator ở cả light và dark; kiểm tra tương phản và không cắt chữ.
- Smoke test thêm/sửa/xóa giao dịch, báo cáo, xuất CSV, đăng xuất.
