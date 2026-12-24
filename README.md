# Coffee Shop Management

## Yêu cầu

- JDK 21 trở lên
- MySQL 8 đang chạy

## Chạy lần đầu trên Windows PowerShell

Mở PowerShell tại thư mục dự án:

```powershell
cd D:\BTLJava
java -version
.\mvnw.cmd -version
```

Maven Wrapper sẽ tự tải Maven 3.9.9 khi chạy lần đầu; cần kết nối Internet.

Ứng dụng dùng database `coffeeshop` và các bảng `taikhoan`, `vaitro`, ... trong
`database/coffe.sql`. Import file này vào MySQL bằng MySQL Workbench trước khi
chạy ứng dụng. File có sẵn các tài khoản mẫu với mật khẩu lưu dạng chữ thường.

Đặt cấu hình kết nối MySQL trong cùng cửa sổ PowerShell sẽ chạy ứng dụng. Thay
giá trị mật khẩu bằng mật khẩu MySQL trên máy của bạn; không cần đặt
`COFFEESHOP_ADMIN_PASSWORD`:

```powershell
$env:COFFEESHOP_DB_HOST = "localhost"
$env:COFFEESHOP_DB_PORT = "3306"
$env:COFFEESHOP_DB_NAME = "coffeeshop"
$env:COFFEESHOP_DB_USER = "root"
$env:COFFEESHOP_DB_PASSWORD = "<mat_khau_MySQL_cua_ban>"
.\mvnw.cmd jetty:run
```

Mở <http://localhost:8080/> và đăng nhập bằng tài khoản mẫu sau khi import:

| Tên đăng nhập | Mật khẩu |
|---|---|
| `quanly` | `QuanLy@123` |
| `nhanvien` | `NhanVien@123` |
| `nhanvien2` | `NhanVien2@123` |

Nếu MySQL dùng username khác `root`, cập nhật `COFFEESHOP_DB_USER` tương ứng.
Không đặt mật khẩu MySQL trong mã nguồn.


## Build riêng

```powershell
.\mvnw.cmd clean package
```

## Phạm vi hiện có

MVP bao gồm đăng nhập, dashboard, quản lý danh mục và CRUD sản phẩm. Mật khẩu
được lưu nguyên văn trong database. Các mục nhân viên, bàn, đơn hàng, thanh toán,
kho và thống kê chưa được triển khai.
