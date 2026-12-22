package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.SanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {

    public List<SanPham> findAvailable() throws SQLException {
        List<SanPham> result = new ArrayList<>();
        String sql = "SELECT sp.MaSanPham, sp.MaDanhMuc, dm.TenDanhMuc, sp.TenSanPham, "
                + "sp.DonGia, sp.TrangThai, sp.MoTa, sp.HinhAnh "
                + "FROM sanpham sp "
                + "LEFT JOIN danhmuc dm ON sp.MaDanhMuc = dm.MaDanhMuc "
                + "WHERE sp.TrangThai = 'Đang bán' ORDER BY sp.TenSanPham";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<SanPham> findAll() throws SQLException {
        List<SanPham> result = new ArrayList<>();
        String sql = "SELECT sp.MaSanPham, sp.MaDanhMuc, dm.TenDanhMuc, sp.TenSanPham, "
                + "sp.DonGia, sp.TrangThai, sp.MoTa, sp.HinhAnh "
                + "FROM sanpham sp "
                + "LEFT JOIN danhmuc dm ON sp.MaDanhMuc = dm.MaDanhMuc "
                + "ORDER BY sp.MaSanPham";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int insert(Connection connection, SanPham sanPham) throws SQLException {
        String sql = "INSERT INTO sanpham (MaDanhMuc, TenSanPham, DonGia, TrangThai, MoTa) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, sanPham.getMaDanhMuc());
            statement.setString(2, sanPham.getTenSanPham());
            statement.setBigDecimal(3, sanPham.getDonGia());
            statement.setString(4, sanPham.getTrangThai());
            statement.setString(5, emptyToNull(sanPham.getMoTa()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Không lấy được mã sản phẩm mới sau khi thêm.");
    }

    /** Cập nhật thông tin cơ bản, KHÔNG ghi cột HinhAnh (module Kho/Nguyên liệu dùng). */
    public void updateInfo(SanPham sanPham) throws SQLException {
        String sql = "UPDATE sanpham "
                + "SET MaDanhMuc = ?, TenSanPham = ?, DonGia = ?, TrangThai = ?, MoTa = ? "
                + "WHERE MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sanPham.getMaDanhMuc());
            statement.setString(2, sanPham.getTenSanPham());
            statement.setBigDecimal(3, sanPham.getDonGia());
            statement.setString(4, sanPham.getTrangThai());
            statement.setString(5, emptyToNull(sanPham.getMoTa()));
            statement.setInt(6, sanPham.getMaSanPham());
            statement.executeUpdate();
        }
    }

    public boolean updateStatus(int maSanPham, String trangThai) throws SQLException {
        String sql = "UPDATE sanpham SET TrangThai = ? WHERE MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, trangThai);
            statement.setInt(2, maSanPham);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsInOrderDetails(int maSanPham) throws SQLException {
        String sql = "SELECT 1 FROM chitiet_donhang WHERE MaSanPham = ? LIMIT 1";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, maSanPham);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public SanPham findById(int maSanPham) throws SQLException {
        String sql = "SELECT sp.MaSanPham, sp.MaDanhMuc, dm.TenDanhMuc, sp.TenSanPham, "
                + "sp.DonGia, sp.TrangThai, sp.MoTa, sp.HinhAnh "
                + "FROM sanpham sp "
                + "LEFT JOIN danhmuc dm ON sp.MaDanhMuc = dm.MaDanhMuc "
                + "WHERE sp.MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, maSanPham);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Thêm sản phẩm kèm hình ảnh (màn hình Thực đơn dùng). */
    public int insert(SanPham sanPham) throws SQLException {
        String sql = "INSERT INTO sanpham (MaDanhMuc, TenSanPham, DonGia, TrangThai, MoTa, HinhAnh) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, sanPham.getMaDanhMuc());
            statement.setString(2, sanPham.getTenSanPham());
            statement.setBigDecimal(3, sanPham.getDonGia());
            statement.setString(4, sanPham.getTrangThai());
            statement.setString(5, emptyToNull(sanPham.getMoTa()));
            statement.setString(6, emptyToNull(sanPham.getHinhAnh()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Không thể lấy mã sản phẩm vừa tạo.");
    }

    /** Cập nhật sản phẩm kèm hình ảnh (màn hình Thực đơn dùng). */
    public boolean update(SanPham sanPham) throws SQLException {
        String sql = "UPDATE sanpham SET MaDanhMuc = ?, TenSanPham = ?, DonGia = ?, "
                + "TrangThai = ?, MoTa = ?, HinhAnh = ? WHERE MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sanPham.getMaDanhMuc());
            statement.setString(2, sanPham.getTenSanPham());
            statement.setBigDecimal(3, sanPham.getDonGia());
            statement.setString(4, sanPham.getTrangThai());
            statement.setString(5, emptyToNull(sanPham.getMoTa()));
            statement.setString(6, emptyToNull(sanPham.getHinhAnh()));
            statement.setInt(7, sanPham.getMaSanPham());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int maSanPham) throws SQLException {
        String sql = "DELETE FROM sanpham WHERE MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, maSanPham);
            return statement.executeUpdate() > 0;
        }
    }

    /** Trùng tên trong cùng danh mục, bỏ qua sản phẩm đang sửa. */
    public boolean existsByName(String tenSanPham, String maDanhMuc, int excludeMaSanPham)
            throws SQLException {
        String sql = "SELECT 1 FROM sanpham WHERE LOWER(TenSanPham) = LOWER(?) "
                + "AND MaDanhMuc = ? AND MaSanPham <> ? LIMIT 1";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tenSanPham);
            statement.setString(2, maDanhMuc);
            statement.setInt(3, excludeMaSanPham);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private SanPham mapRow(ResultSet rs) throws SQLException {
        SanPham product = new SanPham();
        product.setMaSanPham(rs.getInt("MaSanPham"));
        product.setMaDanhMuc(rs.getString("MaDanhMuc"));
        product.setTenDanhMuc(rs.getString("TenDanhMuc"));
        product.setTenSanPham(rs.getString("TenSanPham"));
        product.setDonGia(rs.getBigDecimal("DonGia"));
        product.setTrangThai(rs.getString("TrangThai"));
        product.setMoTa(rs.getString("MoTa"));
        product.setHinhAnh(rs.getString("HinhAnh"));
        return product;
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
