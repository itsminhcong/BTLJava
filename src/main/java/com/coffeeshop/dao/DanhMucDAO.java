package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.DanhMuc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DanhMucDAO {

    public List<DanhMuc> findAll() throws SQLException {
        List<DanhMuc> result = new ArrayList<>();
        String sql = "SELECT MaDanhMuc, TenDanhMuc, MoTa FROM danhmuc ORDER BY MaDanhMuc";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public boolean existsById(String maDanhMuc) throws SQLException {
        String sql = "SELECT 1 FROM danhmuc WHERE MaDanhMuc = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maDanhMuc);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT MaDanhMuc FROM danhmuc WHERE MaDanhMuc LIKE 'DM%'";
        int maxNumber = 0;
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("MaDanhMuc");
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
        return String.format("DM%02d", maxNumber + 1);
    }

    public void insert(DanhMuc danhMuc) throws SQLException {
        String sql = "INSERT INTO danhmuc (MaDanhMuc, TenDanhMuc, MoTa) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, danhMuc.getMaDanhMuc());
            statement.setString(2, danhMuc.getTenDanhMuc());
            statement.setString(3, emptyToNull(danhMuc.getMoTa()));
            statement.executeUpdate();
        }
    }

    public boolean update(DanhMuc danhMuc) throws SQLException {
        String sql = "UPDATE danhmuc SET TenDanhMuc = ?, MoTa = ? WHERE MaDanhMuc = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, danhMuc.getTenDanhMuc());
            statement.setString(2, emptyToNull(danhMuc.getMoTa()));
            statement.setString(3, danhMuc.getMaDanhMuc());
            return statement.executeUpdate() > 0;
        }
    }

    public DanhMuc findById(String maDanhMuc) throws SQLException {
        String sql = "SELECT MaDanhMuc, TenDanhMuc, MoTa FROM danhmuc WHERE MaDanhMuc = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maDanhMuc);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean delete(String maDanhMuc) throws SQLException {
        String sql = "DELETE FROM danhmuc WHERE MaDanhMuc = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maDanhMuc);
            return statement.executeUpdate() > 0;
        }
    }

    public int countProducts(String maDanhMuc) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sanpham WHERE MaDanhMuc = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maDanhMuc);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Trùng tên (không phân biệt hoa thường), bỏ qua danh mục đang sửa. */
    public boolean existsByName(String tenDanhMuc, String excludeMaDanhMuc) throws SQLException {
        String sql = "SELECT 1 FROM danhmuc WHERE LOWER(TenDanhMuc) = LOWER(?) AND MaDanhMuc <> ? LIMIT 1";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tenDanhMuc);
            statement.setString(2, excludeMaDanhMuc == null ? "" : excludeMaDanhMuc);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    private DanhMuc mapRow(ResultSet rs) throws SQLException {
        DanhMuc danhMuc = new DanhMuc();
        danhMuc.setMaDanhMuc(rs.getString("MaDanhMuc"));
        danhMuc.setTenDanhMuc(rs.getString("TenDanhMuc"));
        danhMuc.setMoTa(rs.getString("MoTa"));
        return danhMuc;
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
