package com.coffeeshop.service;

import com.coffeeshop.dao.TaiKhoanDAO;
import com.coffeeshop.model.TaiKhoan;
import com.coffeeshop.utils.PasswordUtil;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.List;

public class TaiKhoanService {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public List<TaiKhoan> findAll() throws SQLException {
        return taiKhoanDAO.findAll();
    }

    public boolean authenticate(String username, String password)
            throws SQLException, GeneralSecurityException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        TaiKhoan taiKhoan = taiKhoanDAO.findByUsername(username.trim());
        if (taiKhoan == null || taiKhoan.getTrangThai() != 1) {
            return false;
        }
        String storedPassword = taiKhoan.getMatKhau();
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        if (storedPassword.startsWith("pbkdf2$")) {
            return PasswordUtil.verify(password, storedPassword);
        }
        return false;
    }

    public void resetPassword(String maTaiKhoan, String newPassword)
            throws SQLException, GeneralSecurityException {
        if (maTaiKhoan == null || maTaiKhoan.isBlank()) {
            throw new IllegalArgumentException("Không tìm thấy mã tài khoản.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        String hashedPassword = PasswordUtil.hash(newPassword);
        taiKhoanDAO.updatePassword(maTaiKhoan, hashedPassword);
    }

    public void updateStatus(String maTaiKhoan, int trangThai) throws SQLException {
        if (maTaiKhoan == null || maTaiKhoan.isBlank()) {
            throw new IllegalArgumentException("Không tìm thấy mã tài khoản.");
        }
        taiKhoanDAO.updateStatus(maTaiKhoan, trangThai == 1 ? 1 : 0);
    }
}
