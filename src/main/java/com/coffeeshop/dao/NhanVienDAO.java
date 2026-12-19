package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.NhanVien;
import com.coffeeshop.model.TaiKhoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {
    private static final String BASE_SELECT =
            "SELECT nv.MaNhanVien, nv.MaTaiKhoan, nv.HoTen, nv.GioiTinh, nv.NgaySinh, "
                    + "nv.SDT, nv.DiaChi, nv.NgayVaoLam, nv.TrangThai, "
                    + "tk.TenTaiKhoan, tk.MaVaiTro, vt.TenVaiTro, tk.TrangThai AS TrangThaiTaiKhoan "
                    + "FROM nhanvien nv "
                    + "LEFT JOIN taikhoan tk ON nv.MaTaiKhoan = tk.MaTaiKhoan "
                    + "LEFT JOIN vaitro vt ON tk.MaVaiTro = vt.MaVaiTro ";

    public List<NhanVien> findAll() throws SQLException {
        List<NhanVien> result = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY nv.MaNhanVien";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<NhanVien> findActive() throws SQLException {
        List<NhanVien> result = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE nv.TrangThai = 'Đang làm' ORDER BY nv.HoTen";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public NhanVien findById(String maNhanVien) throws SQLException {
        String sql = BASE_SELECT + "WHERE nv.MaNhanVien = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maNhanVien);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsById(String maNhanVien) throws SQLException {
        String sql = "SELECT 1 FROM nhanvien WHERE MaNhanVien = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maNhanVien);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT MaNhanVien FROM nhanvien WHERE MaNhanVien LIKE 'NV%'";
        int maxNumber = 0;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("MaNhanVien");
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
        return String.format("NV%03d", maxNumber + 1);
    }

    public void createWithOptionalAccount(NhanVien nhanVien, TaiKhoan taiKhoan) throws SQLException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (taiKhoan != null) {
                    if (taiKhoan.getMaTaiKhoan() == null || taiKhoan.getMaTaiKhoan().isBlank()) {
                        taiKhoan.setMaTaiKhoan(taiKhoanDAO.generateNextId(connection));
                    }
                    taiKhoanDAO.insert(connection, taiKhoan);
                    nhanVien.setMaTaiKhoan(taiKhoan.getMaTaiKhoan());
                }

                String sql = "INSERT INTO nhanvien "
                        + "(MaNhanVien, MaTaiKhoan, HoTen, GioiTinh, NgaySinh, SDT, DiaChi, NgayVaoLam, TrangThai) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, nhanVien.getMaNhanVien());
                    if (nhanVien.getMaTaiKhoan() == null || nhanVien.getMaTaiKhoan().isBlank()) {
                        statement.setNull(2, Types.VARCHAR);
                    } else {
                        statement.setString(2, nhanVien.getMaTaiKhoan());
                    }
                    statement.setString(3, nhanVien.getHoTen());
                    statement.setString(4, nhanVien.getGioiTinh());
                    if (nhanVien.getNgaySinh() == null) {
                        statement.setNull(5, Types.DATE);
                    } else {
                        statement.setDate(5, Date.valueOf(nhanVien.getNgaySinh()));
                    }
                    statement.setString(6, emptyToNull(nhanVien.getSdt()));
                    statement.setString(7, emptyToNull(nhanVien.getDiaChi()));
                    statement.setDate(8, Date.valueOf(nhanVien.getNgayVaoLam()));
                    statement.setString(9, nhanVien.getTrangThai());
                    statement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void updateWithOptionalAccountRole(NhanVien nhanVien, String maVaiTro, Integer trangThaiTaiKhoan)
            throws SQLException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String sql = "UPDATE nhanvien "
                        + "SET HoTen = ?, GioiTinh = ?, NgaySinh = ?, SDT = ?, DiaChi = ?, "
                        + "NgayVaoLam = ?, TrangThai = ? "
                        + "WHERE MaNhanVien = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, nhanVien.getHoTen());
                    statement.setString(2, nhanVien.getGioiTinh());
                    if (nhanVien.getNgaySinh() == null) {
                        statement.setNull(3, Types.DATE);
                    } else {
                        statement.setDate(3, Date.valueOf(nhanVien.getNgaySinh()));
                    }
                    statement.setString(4, emptyToNull(nhanVien.getSdt()));
                    statement.setString(5, emptyToNull(nhanVien.getDiaChi()));
                    statement.setDate(6, Date.valueOf(nhanVien.getNgayVaoLam()));
                    statement.setString(7, nhanVien.getTrangThai());
                    statement.setString(8, nhanVien.getMaNhanVien());
                    statement.executeUpdate();
                }

                if (nhanVien.getMaTaiKhoan() != null && !nhanVien.getMaTaiKhoan().isBlank()
                        && maVaiTro != null && !maVaiTro.isBlank() && trangThaiTaiKhoan != null) {
                    taiKhoanDAO.updateRoleAndStatus(
                            connection, nhanVien.getMaTaiKhoan(), maVaiTro, trangThaiTaiKhoan);
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void assignAccount(String maNhanVien, TaiKhoan taiKhoan) throws SQLException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (taiKhoan.getMaTaiKhoan() == null || taiKhoan.getMaTaiKhoan().isBlank()) {
                    taiKhoan.setMaTaiKhoan(taiKhoanDAO.generateNextId(connection));
                }
                taiKhoanDAO.insert(connection, taiKhoan);

                String sql = "UPDATE nhanvien SET MaTaiKhoan = ? WHERE MaNhanVien = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, taiKhoan.getMaTaiKhoan());
                    statement.setString(2, maNhanVien);
                    statement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void updateStatus(String maNhanVien, String maTaiKhoan, String trangThai, boolean syncAccountStatus)
            throws SQLException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String sql = "UPDATE nhanvien SET TrangThai = ? WHERE MaNhanVien = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, trangThai);
                    statement.setString(2, maNhanVien);
                    statement.executeUpdate();
                }

                if (syncAccountStatus && maTaiKhoan != null && !maTaiKhoan.isBlank()) {
                    int accountStatus = "Đang làm".equals(trangThai) ? 1 : 0;
                    String accountSql = "UPDATE taikhoan SET TrangThai = ? WHERE MaTaiKhoan = ?";
                    try (PreparedStatement accountStmt = connection.prepareStatement(accountSql)) {
                        accountStmt.setInt(1, accountStatus);
                        accountStmt.setString(2, maTaiKhoan);
                        accountStmt.executeUpdate();
                    }
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private NhanVien mapRow(ResultSet rs) throws SQLException {
        NhanVien employee = new NhanVien();
        employee.setMaNhanVien(rs.getString("MaNhanVien"));
        employee.setMaTaiKhoan(rs.getString("MaTaiKhoan"));
        employee.setHoTen(rs.getString("HoTen"));
        employee.setGioiTinh(rs.getString("GioiTinh"));
        Date ngaySinh = rs.getDate("NgaySinh");
        if (ngaySinh != null) {
            employee.setNgaySinh(ngaySinh.toLocalDate());
        }
        employee.setSdt(rs.getString("SDT"));
        employee.setDiaChi(rs.getString("DiaChi"));
        Date ngayVaoLam = rs.getDate("NgayVaoLam");
        if (ngayVaoLam != null) {
            employee.setNgayVaoLam(ngayVaoLam.toLocalDate());
        }
        employee.setTrangThai(rs.getString("TrangThai"));
        employee.setTenTaiKhoan(rs.getString("TenTaiKhoan"));
        employee.setMaVaiTro(rs.getString("MaVaiTro"));
        employee.setTenVaiTro(rs.getString("TenVaiTro"));
        int accountStatus = rs.getInt("TrangThaiTaiKhoan");
        employee.setTrangThaiTaiKhoan(rs.wasNull() ? null : accountStatus);
        return employee;
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
