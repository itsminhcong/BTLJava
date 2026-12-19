package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.TaiKhoan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaiKhoanDAO {

    private static final String SELECT_JOINED =
            "SELECT t.MaTaiKhoan, t.MaVaiTro, t.TenTaiKhoan, t.MatKhau, t.TrangThai, "
                    + "v.TenVaiTro, n.HoTen "
                    + "FROM taikhoan t "
                    + "JOIN vaitro v ON v.MaVaiTro = t.MaVaiTro "
                    + "LEFT JOIN nhanvien n ON n.MaTaiKhoan = t.MaTaiKhoan ";

    /** Tìm tài khoản theo tên đăng nhập. Luôn dùng PreparedStatement (chống SQL Injection). */
    public Optional<TaiKhoan> findByTenTaiKhoan(String tenTaiKhoan) throws SQLException {
        String sql = SELECT_JOINED + "WHERE t.TenTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tenTaiKhoan);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Chỉ dùng cho công cụ chuyển đổi mật khẩu cũ sang dạng băm. */
    public List<TaiKhoan> findAll() throws SQLException {
        List<TaiKhoan> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_JOINED);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public boolean updateMatKhau(String maTaiKhoan, String matKhauDaBam) throws SQLException {
        String sql = "UPDATE taikhoan SET MatKhau = ? WHERE MaTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, matKhauDaBam);
            statement.setString(2, maTaiKhoan);
            return statement.executeUpdate() == 1;
        }
    }

    private TaiKhoan map(ResultSet rs) throws SQLException {
        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaTaiKhoan(rs.getString("MaTaiKhoan"));
        taiKhoan.setMaVaiTro(rs.getString("MaVaiTro"));
        taiKhoan.setTenTaiKhoan(rs.getString("TenTaiKhoan"));
        taiKhoan.setMatKhau(rs.getString("MatKhau"));
        taiKhoan.setTrangThai(rs.getInt("TrangThai"));
        taiKhoan.setTenVaiTro(rs.getString("TenVaiTro"));
        taiKhoan.setHoTen(rs.getString("HoTen"));
        return taiKhoan;
    }
}
