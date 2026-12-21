# Module Đăng nhập & Phân quyền – Coffee Shop

Tài liệu mô tả các file đã thêm/cập nhật khi tích hợp chức năng đăng nhập và phân quyền vào dự án.

---

## 1. Các file đã thêm mới

| File | Vai trò |
|---|---|
| `src/main/java/com/coffeeshop/security/AuthService.java` | Lưu/lấy `SessionUser` trong `VaadinSession`, đổi session ID sau khi đăng nhập, thiết lập timeout 30 phút, xử lý đăng xuất |
| `src/main/java/com/coffeeshop/security/SecurityServiceInitListener.java` | Bộ chặn chạy trước mọi lần điều hướng: chưa đăng nhập thì chuyển về `LoginView`, không đủ quyền thì đưa về `DashboardView` |
| `src/main/java/com/coffeeshop/security/AccessPolicy.java` | Quy tắc phân quyền theo vai trò và route |
| `src/main/java/com/coffeeshop/security/LoginAttemptTracker.java` | Đếm số lần đăng nhập sai theo username để khóa tạm chống brute-force |
| `src/main/java/com/coffeeshop/security/Roles.java` | Hằng số mã vai trò (`VT01` – Quản lý, `VT02` – Nhân viên) |
| `src/main/java/com/coffeeshop/security/SessionUser.java` | Dữ liệu người dùng lưu trong session (không chứa mật khẩu/hash) |
| `src/main/java/com/coffeeshop/security/AuthResult.java` | Kết quả trả về của quá trình đăng nhập (`SUCCESS`, `EMPTY_INPUT`, `INVALID_CREDENTIALS`, `LOCKED_OUT`, `ACCOUNT_DISABLED`, `SYSTEM_ERROR`) |
| `src/main/java/com/coffeeshop/utils/PasswordMigration.java` | Công cụ chạy 1 lần để băm mật khẩu chữ thường cũ trong bảng `taikhoan` |
| `src/main/resources/META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener` | Đăng ký `SecurityServiceInitListener` với Vaadin (**bắt buộc**) |
| `database/login_migration.sql` | Script cập nhật mật khẩu 3 tài khoản mẫu sang định dạng băm PBKDF2 |

## 2. Các file đã merge / cập nhật

Các file cũ trong dự án được **merge** (không ghi đè mất code cũ) để giữ tương thích với chức năng Quản lý nhân viên:

| File | Thay đổi |
|---|---|
| `src/main/java/com/coffeeshop/view/auth/LoginView.java` | Thay bằng giao diện & logic đăng nhập mới (validate, hiển thị lỗi, nhấn Enter để đăng nhập, tự chuyển về `dashboard` nếu đã đăng nhập) |
| `src/main/java/com/coffeeshop/service/TaiKhoanService.java` | Thay `boolean authenticate(...)` bằng `AuthResult authenticate(...)` mới (tích hợp `LoginAttemptTracker`, chống dò user, kiểm tra trạng thái sau khi mật khẩu đúng). Giữ nguyên `findAll()`, `resetPassword(...)`, `updateStatus(...)` |
| `src/main/java/com/coffeeshop/dao/TaiKhoanDAO.java` | Giữ toàn bộ method cũ (`findAll`, `findById`, `findByUsername`, `existsBy*`, `generateNextId`, `insert`, `updateRoleAndStatus`, `updateStatus`, `updatePassword`). Bổ sung `LEFT JOIN nhanvien` lấy `HoTen`, thêm `findByTenTaiKhoan(String)` trả `Optional<TaiKhoan>` và `updateMatKhau(String, String)` |
| `src/main/java/com/coffeeshop/model/TaiKhoan.java` | Giữ constructor & getter/setter cũ. Thêm hằng `TRANG_THAI_HOAT_DONG = 1`, trường `hoTen` (`getHoTen`/`setHoTen`), cập nhật `toString()` để không lộ hash mật khẩu |
| `src/main/java/com/coffeeshop/layout/MainLayout.java` | Thanh top bar hiển thị `Xin chào, <tên hiển thị>!` từ `AuthService.currentUser()`, nút **Đăng xuất** gọi `AuthService.logout()` |
| `src/main/java/com/coffeeshop/layout/Sidebar.java` | Ẩn/hiện các mục menu dựa trên `AccessPolicy.canAccess(user, route)` |

> **Giữ nguyên không sửa:** `model/VaiTro.java`, `dao/VaiTroDAO.java` (bản cũ đã đầy đủ và đang dùng cho `NhanVienService`), `utils/PasswordUtil.java` (tái sử dụng trực tiếp PBKDF2-HMAC-SHA256, 120.000 vòng, salt 16 byte).

---

## 3. Việc bắt buộc phải làm trước khi chạy

Bảng `taikhoan` trong `database/coffe.sql` đang lưu mật khẩu dạng chữ thường (`QuanLy@123`...). Code đăng nhập mới **từ chối** mật khẩu chưa băm.

Chọn **1 trong 2 cách** (chỉ cần chạy 1 lần trên DB `coffeeshop`):

1. **Chạy SQL:** Mở MySQL Workbench / CLI và thực thi `database/login_migration.sql`.
2. **Chạy Java:** Chạy `PasswordMigration.main()` trong IDE (tự động băm mọi tài khoản chưa ở dạng `pbkdf2$...`; chạy lại nhiều lần vẫn an toàn).

> Gợi ý: nên cập nhật lại 3 dòng `INSERT INTO taikhoan` trong `database/coffe.sql` bằng chuỗi hash mới nếu cần gửi DB cho thành viên khác.

---

## 4. Tài khoản mẫu để kiểm thử

Mật khẩu gốc không đổi sau khi chạy migration:

| Tên đăng nhập | Mật khẩu | Vai trò | Mã vai trò |
|---|---|---|---|
| `quanly` | `QuanLy@123` | Quản lý | `VT01` |
| `nhanvien` | `NhanVien@123` | Nhân viên | `VT02` |
| `nhanvien2` | `NhanVien2@123` | Nhân viên | `VT02` |

---

## 5. Phân quyền theo vai trò

Cấu hình tại `AccessPolicy.java`:

```java
private static final Set<String> MANAGER_ONLY_ROUTES = Set.of("employees", "thong-ke");
```

| Route | Chức năng | Quản lý (`VT01`) | Nhân viên (`VT02`) |
|---|---|:---:|:---:|
| `dashboard` | Trang chủ | Có | Có |
| `employees` | Nhân viên | Có | **Chặn** |
| `menu` | Thực đơn | Có | Có |
| `tables` | Bàn | Có | Có |
| `don-hang` | Quản lý đơn hàng | Có | Có |
| `ingredients` | Nguyên liệu | Có | Có |
| `thong-ke` | Thống kê doanh thu | Có | **Chặn** |

> Lưu ý: nếu muốn chặn cả trang **Nguyên liệu** (`ingredients`) đối với Nhân viên, thêm `"ingredients"` vào `MANAGER_ONLY_ROUTES` trong `AccessPolicy.java` — cả menu `Sidebar` lẫn bộ chặn URL sẽ tự động cập nhật theo.

---

## 6. Luồng xử lý đăng nhập & bảo mật

```mermaid
flowchart TD
    A["Người dùng nhập username / password"] --> B{"Bỏ trống?"}
    B -- Có --> E1["EMPTY_INPUT: Yêu cầu nhập đủ"]
    B -- Không --> C{"Vượt giới hạn 50 / 128 ký tự?"}
    C -- Có --> E2["INVALID_CREDENTIALS"]
    C -- Không --> D{"Đang bị khóa tạm?"}
    D -- Có --> E3["LOCKED_OUT: Báo số phút chờ"]
    D -- Không --> F["Truy vấn TAIKHOAN (PreparedStatement) + xác minh PBKDF2"]
    F --> G{"Đúng mật khẩu?"}
    G -- "Không (hoặc không có user)" --> H["Ghi nhận lỗi (sai 5 lần / 15p -> khóa 5p)"] --> E2
    G -- Có --> I["Xóa bộ đếm lỗi"] --> J{"TrangThai == 1?"}
    J -- Không --> E4["ACCOUNT_DISABLED: Tài khoản bị khóa"]
    J -- Có --> K["Đổi Session ID + lưu SessionUser (timeout 30p) -> dashboard"]
```

Các cơ chế bảo mật đã áp dụng:
- Mật khẩu lưu dạng băm `pbkdf2$<iterations>$<salt>$<hash>`, so sánh bằng `MessageDigest.isEqual`.
- Truy vấn DB hoàn toàn dùng `PreparedStatement` (chống SQL Injection).
- Thông báo lỗi chung cho sai tên đăng nhập/mật khẩu; tài khoản không tồn tại vẫn chạy phép băm giả (`dummyHash`) để tránh lộ username qua thời gian phản hồi.
- Chỉ kiểm tra trạng thái khóa (`TrangThai != 1`) **sau khi** mật khẩu đúng.
- Khóa tạm 5 phút nếu nhập sai 5 lần trong vòng 15 phút (lưu trong bộ nhớ, reset khi restart server).
- Giới hạn độ dài username (50) và mật khẩu (128).
- Đổi session ID sau khi đăng nhập (chống session fixation), timeout 30 phút, hủy session khi đăng xuất.
- Không lưu mật khẩu/hash trong `VaadinSession`, không in qua `toString()` hay log.
- Chặn trực tiếp ở tầng route qua `SecurityServiceInitListener` (gõ URL thủ công vẫn bị chặn dù không qua menu).

---

## 7. Lưu ý cho nhóm khi phát triển tiếp

- Tạo tài khoản mới trong `NhanVienService.buildValidatedAccount(...)` và đặt lại mật khẩu trong `TaiKhoanService.resetPassword(...)` **đã băm sẵn bằng `PasswordUtil.hash(...)`**, không cần sửa thêm.
- Khi thêm route/trang mới chỉ dành cho Quản lý, bổ sung tên route vào `MANAGER_ONLY_ROUTES` trong `AccessPolicy.java` và kiểm tra bằng `AccessPolicy.canAccess(user, "<route>")` trong `Sidebar.java`.
- Khi build/chạy dự án bằng Maven cần có sẵn Node.js/mạng cho bước `vaadin:prepare-frontend`. Phần biên dịch Java (`.\mvnw.cmd compiler:compile -o`) và copy resource (`.\mvnw.cmd resources:resources -o`) đã chạy thành công.
