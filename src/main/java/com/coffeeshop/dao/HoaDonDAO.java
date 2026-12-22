package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.HoaDon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    // Lấy danh sách hóa đơn kèm thông tin đơn hàng
    public List<HoaDon> findAll() throws SQLException {
        List<HoaDon> result = new ArrayList<>();

        String sql = "SELECT hd.MaHoaDon, hd.MaDonHang, "
                + "hd.MaPhuongThuc, pt.TenPhuongThuc, "
                + "hd.TongTien, hd.TrangThai, "
                + "dh.MaBan, b.TenBan, "
                + "dh.MaNhanVien, nv.HoTen, dh.NgayTao "
                + "FROM hoadon hd "
                + "JOIN phuongthucthanhtoan pt "
                + "ON pt.MaPhuongThuc = hd.MaPhuongThuc "
                + "JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "JOIN ban b ON b.MaBan = dh.MaBan "
                + "JOIN nhanvien nv ON nv.MaNhanVien = dh.MaNhanVien "
                + "ORDER BY dh.NgayTao DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                result.add(mapResult(rs));
            }
        }

        return result;
    }

    // Tìm hóa đơn theo mã
    public HoaDon findById(String maHoaDon) throws SQLException {
        String sql = "SELECT hd.MaHoaDon, hd.MaDonHang, "
                + "hd.MaPhuongThuc, pt.TenPhuongThuc, "
                + "hd.TongTien, hd.TrangThai, "
                + "dh.MaBan, b.TenBan, "
                + "dh.MaNhanVien, nv.HoTen, dh.NgayTao "
                + "FROM hoadon hd "
                + "JOIN phuongthucthanhtoan pt "
                + "ON pt.MaPhuongThuc = hd.MaPhuongThuc "
                + "JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "JOIN ban b ON b.MaBan = dh.MaBan "
                + "JOIN nhanvien nv ON nv.MaNhanVien = dh.MaNhanVien "
                + "WHERE hd.MaHoaDon = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, maHoaDon);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResult(rs);
                }
            }
        }

        return null;
    }

    // Ánh xạ dữ liệu truy vấn thành Model HoaDon
    private HoaDon mapResult(ResultSet rs) throws SQLException {
        HoaDon invoice = new HoaDon();

        invoice.setMaHoaDon(rs.getString("MaHoaDon"));
        invoice.setMaDonHang(rs.getInt("MaDonHang"));
        invoice.setMaPhuongThuc(rs.getString("MaPhuongThuc"));
        invoice.setTenPhuongThuc(rs.getString("TenPhuongThuc"));
        invoice.setTongTien(rs.getBigDecimal("TongTien"));
        invoice.setTrangThai(rs.getString("TrangThai"));

        invoice.setMaBan(rs.getString("MaBan"));
        invoice.setTenBan(rs.getString("TenBan"));
        invoice.setMaNhanVien(rs.getString("MaNhanVien"));
        invoice.setTenNhanVien(rs.getString("HoTen"));

        if (rs.getTimestamp("NgayTao") != null) {
            invoice.setNgayTao(
                    rs.getTimestamp("NgayTao").toLocalDateTime());
        }

        return invoice;
    }
}
