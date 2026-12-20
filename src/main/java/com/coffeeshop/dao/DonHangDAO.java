package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.DonHang;
import com.coffeeshop.model.ChiTietDonHang;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DonHangDAO {
    public List<DonHang> findAll() throws SQLException {
        List<DonHang> result = new ArrayList<>();
        String sql = "SELECT dh.MaDonHang, dh.MaNhanVien, nv.HoTen, dh.MaBan, b.TenBan, "
                + "dh.NgayTao, dh.TrangThai, dh.GhiChu, "
                + "COALESCE(SUM(ct.ThanhTien), hd.TongTien, 0) AS TongTien "
                + "FROM donhang dh "
                + "JOIN nhanvien nv ON nv.MaNhanVien = dh.MaNhanVien "
                + "JOIN ban b ON b.MaBan = dh.MaBan "
                + "LEFT JOIN chitiet_donhang ct ON ct.MaDonHang = dh.MaDonHang "
                + "LEFT JOIN hoadon hd ON hd.MaDonHang = dh.MaDonHang "
                + "GROUP BY dh.MaDonHang, dh.MaNhanVien, nv.HoTen, dh.MaBan, b.TenBan, "
                + "dh.NgayTao, dh.TrangThai, dh.GhiChu, hd.TongTien "
                + "ORDER BY dh.NgayTao DESC";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapOrder(rs));
            }
        }
        return result;
    }

    public int create(String employeeId, String tableId, String note,
                      List<ChiTietDonHang> details) throws SQLException {
        if (details == null || details.isEmpty()) {
            throw new SQLException("Đơn hàng phải có ít nhất một sản phẩm");
        }

        String insertOrder = "INSERT INTO donhang (MaNhanVien, MaBan, NgayTao, TrangThai, GhiChu) "
                + "VALUES (?, ?, NOW(), 'Chờ thanh toán', ?)";
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                lockAvailableTable(connection, tableId);
                setCurrentProductPrices(connection, details);
                try (PreparedStatement orderStatement = connection.prepareStatement(
                        insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    orderStatement.setString(1, employeeId);
                    orderStatement.setString(2, tableId);
                    orderStatement.setString(3, note);
                    orderStatement.executeUpdate();
                    try (ResultSet keys = orderStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không tạo được mã đơn hàng");
                        }
                        int orderId = keys.getInt(1);
                        insertDetails(connection, orderId, details);
                        updateTableStatus(connection, tableId, "Đang sử dụng");
                        connection.commit();
                        return orderId;
                    }
                }
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void lockAvailableTable(Connection connection, String tableId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT TrangThai FROM ban WHERE MaBan = ? FOR UPDATE")) {
            statement.setString(1, tableId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy bàn đã chọn.");
                }
                if (!"Trống".equals(rs.getString("TrangThai"))) {
                    throw new SQLException("Bàn đã được sử dụng. Vui lòng chọn bàn khác.");
                }
            }
        }
    }

    private void setCurrentProductPrices(Connection connection, List<ChiTietDonHang> details)
            throws SQLException {
        String sql = "SELECT DonGia, TrangThai FROM sanpham WHERE MaSanPham = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (ChiTietDonHang detail : details) {
                if (detail == null || detail.getSoLuong() < 1) {
                    throw new SQLException("Sản phẩm hoặc số lượng trong đơn không hợp lệ.");
                }
                statement.setInt(1, detail.getMaSanPham());
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy sản phẩm trong đơn hàng.");
                    }
                    if (!"Đang bán".equals(rs.getString("TrangThai"))) {
                        throw new SQLException("Sản phẩm đã ngừng kinh doanh.");
                    }
                    detail.setDonGia(rs.getBigDecimal("DonGia"));
                }
            }
        }
    }

    public void updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE donhang SET TrangThai = ? WHERE MaDonHang = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, orderId);
            statement.executeUpdate();
        }
    }

    public void payOrder(int orderId, String paymentMethodId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                try (PreparedStatement sumStatement = connection.prepareStatement(
                        "SELECT COALESCE(SUM(ThanhTien), 0) FROM chitiet_donhang WHERE MaDonHang = ?")) {
                    sumStatement.setInt(1, orderId);
                    try (ResultSet rs = sumStatement.executeQuery()) {
                        rs.next();
                        total = rs.getBigDecimal(1);
                    }
                }
                try (PreparedStatement invoice = connection.prepareStatement(
                        "INSERT INTO hoadon (MaHoaDon, MaDonHang, MaPhuongThuc, TongTien, TrangThai) "
                                + "VALUES (?, ?, ?, ?, 'Đã thanh toán') "
                                + "ON DUPLICATE KEY UPDATE MaPhuongThuc = VALUES(MaPhuongThuc), "
                                + "TongTien = VALUES(TongTien), TrangThai = 'Đã thanh toán'",
                        Statement.NO_GENERATED_KEYS)) {
                    invoice.setString(1, "HD" + String.format("%06d", orderId));
                    invoice.setInt(2, orderId);
                    invoice.setString(3, paymentMethodId);
                    invoice.setBigDecimal(4, total);
                    invoice.executeUpdate();
                }
                try (PreparedStatement order = connection.prepareStatement(
                        "UPDATE donhang SET TrangThai = 'Đã thanh toán' WHERE MaDonHang = ?")) {
                    order.setInt(1, orderId);
                    order.executeUpdate();
                }
                try (PreparedStatement table = connection.prepareStatement(
                        "UPDATE ban b JOIN donhang dh ON dh.MaBan = b.MaBan "
                                + "SET b.TrangThai = 'Trống' WHERE dh.MaDonHang = ?")) {
                    table.setInt(1, orderId);
                    table.executeUpdate();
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

    public void delete(int orderId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM hoadon WHERE MaDonHang = ?")) {
                    statement.setInt(1, orderId); statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM chitiet_donhang WHERE MaDonHang = ?")) {
                    statement.setInt(1, orderId); statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ban b JOIN donhang dh ON dh.MaBan = b.MaBan "
                                + "SET b.TrangThai = 'Trống' WHERE dh.MaDonHang = ?")) {
                    statement.setInt(1, orderId); statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM donhang WHERE MaDonHang = ?")) {
                    statement.setInt(1, orderId); statement.executeUpdate();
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

    public BigDecimal getRevenue(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COALESCE(SUM(hd.TongTien), 0) FROM hoadon hd "
                + "JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "WHERE hd.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    public int countPaidOrders(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(*) FROM hoadon hd JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "WHERE hd.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet rs = statement.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public Map<LocalDate, BigDecimal> getDailyRevenue(LocalDate from, LocalDate to) throws SQLException {
        Map<LocalDate, BigDecimal> result = new LinkedHashMap<>();
        String sql = "SELECT DATE(dh.NgayTao) AS Ngay, SUM(hd.TongTien) AS DoanhThu "
                + "FROM hoadon hd JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "WHERE hd.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ? "
                + "GROUP BY DATE(dh.NgayTao) ORDER BY Ngay";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) result.put(rs.getDate("Ngay").toLocalDate(), rs.getBigDecimal("DoanhThu"));
            }
        }
        return result;
    }

    public Map<String, Integer> getTopProducts(LocalDate from, LocalDate to) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        String sql = "SELECT sp.TenSanPham, SUM(ct.SoLuong) AS SoLuong "
                + "FROM chitiet_donhang ct JOIN donhang dh ON dh.MaDonHang = ct.MaDonHang "
                + "JOIN sanpham sp ON sp.MaSanPham = ct.MaSanPham "
                + "WHERE dh.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ? "
                + "GROUP BY sp.MaSanPham, sp.TenSanPham "
                + "ORDER BY SoLuong DESC LIMIT 10";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) result.put(rs.getString("TenSanPham"), rs.getInt("SoLuong"));
            }
        }
        return result;
    }

    private void insertDetails(Connection connection, int orderId,
                               List<ChiTietDonHang> details) throws SQLException {
        String sql = "INSERT INTO chitiet_donhang "
                + "(MaCTDH, MaDonHang, MaSanPham, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int sequence = 1;
            for (ChiTietDonHang detail : details) {
                BigDecimal total = detail.getDonGia().multiply(
                        BigDecimal.valueOf(detail.getSoLuong()));
                statement.setString(1, "CT" + orderId + "-" + String.format("%02d", sequence++));
                statement.setInt(2, orderId);
                statement.setInt(3, detail.getMaSanPham());
                statement.setInt(4, detail.getSoLuong());
                statement.setBigDecimal(5, detail.getDonGia());
                statement.setBigDecimal(6, total);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void updateTableStatus(Connection connection, String tableId, String status)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE ban SET TrangThai = ? WHERE MaBan = ?")) {
            statement.setString(1, status);
            statement.setString(2, tableId);
            statement.executeUpdate();
        }
    }

    private DonHang mapOrder(ResultSet rs) throws SQLException {
        DonHang order = new DonHang();
        order.setMaDonHang(rs.getInt("MaDonHang"));
        order.setMaNhanVien(rs.getString("MaNhanVien"));
        order.setTenNhanVien(rs.getString("HoTen"));
        order.setMaBan(rs.getString("MaBan"));
        order.setTenBan(rs.getString("TenBan"));
        order.setNgayTao(rs.getTimestamp("NgayTao").toLocalDateTime());
        order.setTrangThai(rs.getString("TrangThai"));
        order.setGhiChu(rs.getString("GhiChu"));
        order.setTongTien(rs.getBigDecimal("TongTien"));
        return order;
    }
}
