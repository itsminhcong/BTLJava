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
            "SELECT tk.MaTaiKhoan, tk.MaVaiTro, vt.TenVaiTro, tk.TenTaiKhoan, tk.MatKhau, tk.TrangThai, nv.HoTen "
                    + "FROM taikhoan tk "
                    + "LEFT JOIN vaitro vt ON tk.MaVaiTro = vt.MaVaiTro "
                    + "LEFT JOIN nhanvien nv ON nv.MaTaiKhoan = tk.MaTaiKhoan ";

    public List<TaiKhoan> findAll() throws SQLException {
        List<TaiKhoan> result = new ArrayList<>();
        String sql = SELECT_JOINED + "ORDER BY tk.MaTaiKhoan";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public TaiKhoan findById(String maTaiKhoan) throws SQLException {
        String sql = SELECT_JOINED + "WHERE tk.MaTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maTaiKhoan);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public TaiKhoan findByUsername(String tenTaiKhoan) throws SQLException {
        return findByTenTaiKhoan(tenTaiKhoan).orElse(null);
    }

    /** Tìm tài khoản theo tên đăng nhập. Luôn dùng PreparedStatement (chống SQL Injection). */
    public Optional<TaiKhoan> findByTenTaiKhoan(String tenTaiKhoan) throws SQLException {
        String sql = SELECT_JOINED + "WHERE tk.TenTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tenTaiKhoan);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public boolean existsByUsername(String tenTaiKhoan) throws SQLException {
        String sql = "SELECT 1 FROM taikhoan WHERE TenTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tenTaiKhoan);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsById(String maTaiKhoan) throws SQLException {
        String sql = "SELECT 1 FROM taikhoan WHERE MaTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maTaiKhoan);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String generateNextId() throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            return generateNextId(connection);
        }
    }

    public String generateNextId(Connection connection) throws SQLException {
        String sql = "SELECT MaTaiKhoan FROM taikhoan WHERE MaTaiKhoan LIKE 'TK%'";
        int maxNumber = 0;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("MaTaiKhoan");
                if (id != null && id.length() > 2) {
                    try {
                        int number = Integer.parseInt(id.substring(2));
                        if (number > maxNumber) {
                            maxNumber = number;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("TK%03d", maxNumber + 1);
    }

    public void insert(Connection connection, TaiKhoan taiKhoan) throws SQLException {
        String sql = "INSERT INTO taikhoan (MaTaiKhoan, MaVaiTro, TenTaiKhoan, MatKhau, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, taiKhoan.getMaTaiKhoan());
            statement.setString(2, taiKhoan.getMaVaiTro());
            statement.setString(3, taiKhoan.getTenTaiKhoan());
            statement.setString(4, taiKhoan.getMatKhau());
            statement.setInt(5, taiKhoan.getTrangThai());
            statement.executeUpdate();
        }
    }

    public void updateRoleAndStatus(Connection connection, String maTaiKhoan, String maVaiTro, int trangThai)
            throws SQLException {
        String sql = "UPDATE taikhoan SET MaVaiTro = ?, TrangThai = ? WHERE MaTaiKhoan = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maVaiTro);
            statement.setInt(2, trangThai);
            statement.setString(3, maTaiKhoan);
            statement.executeUpdate();
        }
    }

    public void updateStatus(String maTaiKhoan, int trangThai) throws SQLException {
        String sql = "UPDATE taikhoan SET TrangThai = ? WHERE MaTaiKhoan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, trangThai);
            statement.setString(2, maTaiKhoan);
            statement.executeUpdate();
        }
    }

    public void updatePassword(String maTaiKhoan, String hashedPassword) throws SQLException {
        updateMatKhau(maTaiKhoan, hashedPassword);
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

    private TaiKhoan mapRow(ResultSet rs) throws SQLException {
        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaTaiKhoan(rs.getString("MaTaiKhoan"));
        taiKhoan.setMaVaiTro(rs.getString("MaVaiTro"));
        taiKhoan.setTenVaiTro(rs.getString("TenVaiTro"));
        taiKhoan.setTenTaiKhoan(rs.getString("TenTaiKhoan"));
        taiKhoan.setMatKhau(rs.getString("MatKhau"));
        taiKhoan.setTrangThai(rs.getInt("TrangThai"));
        taiKhoan.setHoTen(rs.getString("HoTen"));
        return taiKhoan;
    }
}
