package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.SanPham;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {
    public List<SanPham> findAvailable() throws SQLException {
        List<SanPham> result = new ArrayList<>();
        String sql = "SELECT MaSanPham, TenSanPham, DonGia, TrangThai "
                + "FROM sanpham WHERE TrangThai = 'Đang bán' ORDER BY TenSanPham";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                SanPham product = new SanPham();
                product.setMaSanPham(rs.getInt("MaSanPham"));
                product.setTenSanPham(rs.getString("TenSanPham"));
                product.setDonGia(rs.getBigDecimal("DonGia"));
                product.setTrangThai(rs.getString("TrangThai"));
                result.add(product);
            }
        }
        return result;
    }
}
