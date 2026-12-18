package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.ChiTietDonHang;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChiTietDonHangDAO {
    public List<ChiTietDonHang> findByOrder(int orderId) throws SQLException {
        List<ChiTietDonHang> result = new ArrayList<>();
        String sql = "SELECT ct.MaCTDH, ct.MaDonHang, ct.MaSanPham, sp.TenSanPham, "
                + "ct.SoLuong, ct.DonGia, ct.ThanhTien "
                + "FROM chitiet_donhang ct JOIN sanpham sp ON sp.MaSanPham = ct.MaSanPham "
                + "WHERE ct.MaDonHang = ? ORDER BY ct.MaCTDH";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    ChiTietDonHang detail = new ChiTietDonHang();
                    detail.setMaChiTiet(rs.getString("MaCTDH"));
                    detail.setMaDonHang(rs.getInt("MaDonHang"));
                    detail.setMaSanPham(rs.getInt("MaSanPham"));
                    detail.setTenSanPham(rs.getString("TenSanPham"));
                    detail.setSoLuong(rs.getInt("SoLuong"));
                    detail.setDonGia(rs.getBigDecimal("DonGia"));
                    detail.setThanhTien(rs.getBigDecimal("ThanhTien"));
                    result.add(detail);
                }
            }
        }
        return result;
    }
}
