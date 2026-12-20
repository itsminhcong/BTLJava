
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

    // Lấy toàn bộ danh mục
    public List<DanhMuc> findAll() throws SQLException {
        List<DanhMuc> result = new ArrayList<>();

        String sql = "SELECT MaDanhMuc, TenDanhMuc, MoTa "
                + "FROM danhmuc ORDER BY TenDanhMuc";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                DanhMuc category = new DanhMuc();
                category.setMaDanhMuc(rs.getString("MaDanhMuc"));
                category.setTenDanhMuc(rs.getString("TenDanhMuc"));
                category.setMoTa(rs.getString("MoTa"));

                result.add(category);
            }
        }

        return result;
    }

    // Tìm danh mục theo mã
    public DanhMuc findById(String maDanhMuc) throws SQLException {
        String sql = "SELECT MaDanhMuc, TenDanhMuc, MoTa "
                + "FROM danhmuc WHERE MaDanhMuc = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, maDanhMuc);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    DanhMuc category = new DanhMuc();
                    category.setMaDanhMuc(rs.getString("MaDanhMuc"));
                    category.setTenDanhMuc(rs.getString("TenDanhMuc"));
                    category.setMoTa(rs.getString("MoTa"));

                    return category;
                }
            }
        }

        return null;
    }

    // Thêm danh mục
    public void insert(DanhMuc category) throws SQLException {
        String sql = "INSERT INTO danhmuc "
                + "(MaDanhMuc, TenDanhMuc, MoTa) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getMaDanhMuc());
            statement.setString(2, category.getTenDanhMuc());
            statement.setString(3, category.getMoTa());

            statement.executeUpdate();
        }
    }

    // Cập nhật danh mục
    public boolean update(DanhMuc category) throws SQLException {
        String sql = "UPDATE danhmuc SET TenDanhMuc = ?, MoTa = ? "
                + "WHERE MaDanhMuc = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getTenDanhMuc());
            statement.setString(2, category.getMoTa());
            statement.setString(3, category.getMaDanhMuc());

            return statement.executeUpdate() > 0;
        }
    }

    // Xóa danh mục
    public boolean delete(String maDanhMuc) throws SQLException {
        String sql = "DELETE FROM danhmuc WHERE MaDanhMuc = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, maDanhMuc);

            return statement.executeUpdate() > 0;
        }
    }
}
