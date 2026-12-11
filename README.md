# Coffee Shop Management

## Yêu cầu

- JDK 21 trở lên
- MySQL 8 đang chạy

## Chạy lần đầu trên Windows PowerShell

Mở PowerShell tại thư mục dự án:

```powershell
cd D:\CoffeShopManagement
java -version
.\mvnw.cmd -version
```

Maven Wrapper sẽ tự tải Maven 3.9.9 khi chạy lần đầu; cần kết nối Internet.

Đặt cấu hình MySQL. Mật khẩu admin bên dưới là mật khẩu bạn tự chọn và chỉ được
dùng để tạo tài khoản `admin` trong lần chạy đầu tiên:

```powershell
$env:COFFEESHOP_DB_HOST = "localhost"
$env:COFFEESHOP_DB_PORT = "3306"
$env:COFFEESHOP_DB_NAME = "CoffeeShop"
$env:COFFEESHOP_DB_USER = "root"
$env:COFFEESHOP_DB_PASSWORD = "mat_khau"
$env:COFFEESHOP_ADMIN_PASSWORD = "123456"
.\mvnw.cmd jetty:run
```

Ứng dụng sẽ tự tạo database, các bảng và một số danh mục mặc định. Tài khoản ban
đầu là `admin`, mật khẩu là giá trị `123456`.
Sau đó mở <http://localhost:8080/>.


## Build riêng

```powershell
.\mvnw.cmd clean package
```

## Phạm vi hiện có

MVP bao gồm đăng nhập, dashboard, quản lý danh mục và CRUD sản phẩm. Mật khẩu
được lưu dưới dạng PBKDF2 hash. Các mục nhân viên, bàn, đơn hàng, thanh toán,
kho và thống kê chưa được triển khai.
