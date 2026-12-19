# Module Đăng nhập – Coffee Shop


## 1. Danh sách file

| File | Việc |
|---|---|
| `view/auth/LoginView.java` | **Thay thế** file cũ. Giao diện đăng nhập (giữ nguyên bố cục như thiết kế) |
| `service/TaiKhoanService.java` | Nghiệp vụ đăng nhập (bước 6–8 của use case) |
| `dao/TaiKhoanDAO.java`, `dao/VaiTroDAO.java` | Truy vấn TAIKHOAN / VAITRO bằng PreparedStatement |
| `model/TaiKhoan.java`, `model/VaiTro.java` | Entity |
| `security/AuthService.java` | Lưu/xóa người dùng trong session, đăng xuất |
| `security/SecurityServiceInitListener.java` | Chặn mọi trang nếu chưa đăng nhập / không đủ quyền |
| `security/AccessPolicy.java` | Bảng phân quyền theo vai trò |
| `security/LoginAttemptTracker.java` | Khóa tạm khi sai mật khẩu nhiều lần |
| `security/Roles, SessionUser, AuthResult.java` | Lớp hỗ trợ |
| `utils/PasswordMigration.java` | Công cụ băm mật khẩu cũ (chạy 1 lần) |
| `resources/META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener` | Đăng ký bộ chặn trên (**bắt buộc**, nếu thiếu thì trang chủ vẫn vào được bằng URL) |
| `database/login_migration.sql` | Cập nhật mật khẩu 3 tài khoản mẫu sang dạng băm |

Dùng lại `PasswordUtil.java` có sẵn trong dự án (PBKDF2-HMAC-SHA256, 120.000 vòng, salt ngẫu nhiên). Không sửa file nào của người khác.

## 2. Việc bạn phải làm để chạy được

**Bước 1 – Bấm mật khẩu trong DB (quan trọng).** File `database/coffe.sql` của nhóm đang lưu mật khẩu dạng chữ thường (`QuanLy@123`...). Code đăng nhập **từ chối** mật khẩu chưa băm. Chọn 1 trong 2 cách:
- Chạy `database/login_migration.sql` trong MySQL, hoặc
- Chạy `PasswordMigration.main()` trong IDE (băm mọi tài khoản chưa băm, chạy lại nhiều lần vẫn an toàn).

Nhớ báo nhóm: khi thêm tài khoản mới (chức năng Nhân viên), phải lưu `PasswordUtil.hash(matKhau)` chứ không lưu mật khẩu gốc. Nên cập nhật luôn `coffe.sql` của nhóm bằng các hash mới.

**Bước 2 – Copy file** trong `src/` vào dự án đúng đường dẫn, ghi đè `LoginView.java`, `TaiKhoan.java`, `VaiTro.java`, `TaiKhoanDAO.java`, `VaiTroDAO.java`, `TaiKhoanService.java` (các file này đang là lớp rỗng).

**Bước 3 – Nút Đăng xuất và tên người dùng** (sửa 1 chỗ trong `layout/MainLayout.java`, nhờ bạn phụ trách layout hoặc tự sửa):

```java
private HorizontalLayout createTopBar() {
    SessionUser user = AuthService.currentUser();
    Span username = new Span("Xin chào, " + (user != null ? user.tenHienThi() : "") + "!");
    Button logout = new Button("Đăng xuất", event -> AuthService.logout());
    ...
```

**Bước 4 (tùy chọn) – Ẩn menu theo quyền** trong `layout/Sidebar.java`:

```java
SessionUser user = AuthService.currentUser();
if (AccessPolicy.canAccess(user, "employees")) {
    sideNav.addItem(new SideNavItem("Nhân viên", "employees"));
}
// tương tự cho "thong-ke", "ingredients"
```
Dù không làm bước 4, người dùng vẫn bị chặn ở tầng route nên không vào được bằng cách gõ URL.

## 3. Bảo mật đã làm

- Mật khẩu lưu dạng băm PBKDF2 + salt riêng, so sánh bằng `MessageDigest.isEqual` (thời gian không đổi).
- Truy vấn dùng `PreparedStatement` (chống SQL Injection).
- Thông báo lỗi chung "Tên đăng nhập hoặc mật khẩu không chính xác", không cho biết sai tên hay sai mật khẩu. Tên không tồn tại vẫn tốn thời gian băm như tên có thật (chống dò tên tài khoản).
- Chỉ kiểm tra trạng thái khóa tài khoản **sau khi** mật khẩu đúng.
- Sai 5 lần trong 15 phút thì khóa tên đó 5 phút (đếm trong bộ nhớ; khởi động lại server sẽ reset).
- Giới hạn độ dài tên 50 / mật khẩu 128 ký tự.
- Đổi session id sau khi đăng nhập (chống session fixation), session hết hạn sau 30 phút không hoạt động, đăng xuất hủy session.
- Mọi route (trừ trang đăng nhập) đều bị chặn nếu chưa đăng nhập; đăng nhập rồi vào trang không đủ quyền sẽ bị đưa về Trang chủ.
- Không lưu hash/mật khẩu trong session, không ghi mật khẩu vào log.

## 4. Phân quyền (giả định của mình, sửa được)

Đề không nói rõ nhân viên được vào trang nào, nên mình đặt: **Quản lý** vào mọi trang; **Nhân viên** không vào `employees`, `ingredients`, `thong-ke`. Muốn đổi, sửa tập `MANAGER_ONLY_ROUTES` trong `AccessPolicy.java`.

## 5. Tài khoản thử (mật khẩu giữ nguyên như coffe.sql)

| Tên đăng nhập | Mật khẩu | Vai trò |
|---|---|---|
| quanly | QuanLy@123 | Quản lý |
| nhanvien | NhanVien@123 | Nhân viên |
| nhanvien2 | NhanVien2@123 | Nhân viên |

Đây là mật khẩu demo, nên đổi trước khi triển khai thật.



