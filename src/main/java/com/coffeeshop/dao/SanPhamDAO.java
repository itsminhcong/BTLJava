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

    public void update(SanPham sanPham) throws SQLException {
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

    public void updateStatus(int maSanPham, String trangThai) throws SQLException {
        String sql = "UPDATE sanpham SET TrangThai = ? WHERE MaSanPham = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, trangThai);
            statement.setInt(2, maSanPham);
            statement.executeUpdate();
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
