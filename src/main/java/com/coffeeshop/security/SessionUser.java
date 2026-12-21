package com.coffeeshop.security;

import java.io.Serializable;

/** Thông tin người dùng lưu trong session sau khi đăng nhập. Không chứa mật khẩu/hash. */
public record SessionUser(String maTaiKhoan, String tenTaiKhoan, String maVaiTro,
                          String tenVaiTro, String hoTen) implements Serializable {

    public boolean isQuanLy() {
        return Roles.QUAN_LY.equals(maVaiTro);
    }

    public String tenHienThi() {
        return hoTen != null && !hoTen.isBlank() ? hoTen : tenTaiKhoan;
    }
}
