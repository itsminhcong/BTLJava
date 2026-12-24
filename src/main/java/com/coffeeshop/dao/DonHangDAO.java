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

    // 1. LẤY DANH SÁCH ĐƠN HÀNG
    public List<DonHang> findAll() throws SQLException {
        List<DonHang> result = new ArrayList<>();

        String sql = "SELECT dh.MaDonHang, dh.MaNhanVien, nv.HoTen, "
                + "dh.MaBan, b.TenBan, dh.NgayTao, dh.TrangThai, dh.GhiChu, "
                + "COALESCE(SUM(ct.ThanhTien), hd.TongTien, 0) AS TongTien "
                + "FROM donhang dh "
                + "JOIN nhanvien nv ON nv.MaNhanVien = dh.MaNhanVien "
                + "JOIN ban b ON b.MaBan = dh.MaBan "
                + "LEFT JOIN chitiet_donhang ct ON ct.MaDonHang = dh.MaDonHang "
                + "LEFT JOIN hoadon hd ON hd.MaDonHang = dh.MaDonHang "
                + "GROUP BY dh.MaDonHang, dh.MaNhanVien, nv.HoTen, "
                + "dh.MaBan, b.TenBan, dh.NgayTao, dh.TrangThai, "
                + "dh.GhiChu, hd.TongTien "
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

    // 2. TẠO ĐƠN HÀNG
    public int create(String employeeId, String tableId, String note,
                      List<ChiTietDonHang> details) throws SQLException {

        if (details == null || details.isEmpty()) {
            throw new SQLException("Đơn hàng phải có ít nhất một sản phẩm");
        }

        if (tableId == null || tableId.isBlank()) {
            throw new SQLException("Vui lòng chọn bàn");
        }

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // 1. Khóa bàn để tránh tạo đơn đồng thời; bàn phải đang "Trống".
                lockAvailableTable(connection, tableId.trim());

                // 1b. Lấy đơn giá hiện tại từ DB và chỉ cho phép món đang bán.
                setCurrentProductPrices(connection, details);

                // 2. Kiểm tra bàn có đơn chưa thanh toán hay không.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT COUNT(*) FROM donhang "
                        + "WHERE MaBan = ? AND TrangThai <> 'Đã thanh toán'")) {

                    statement.setString(1, tableId.trim());

                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) > 0) {
                            throw new SQLException(
                                    "Bàn này đang có đơn hàng chưa thanh toán");
                        }
                    }
                }

                // 3. Tạo đơn hàng.
                String insertOrder = "INSERT INTO donhang "
                        + "(MaNhanVien, MaBan, NgayTao, TrangThai, GhiChu) "
                        + "VALUES (?, ?, NOW(), 'Chờ thanh toán', ?)";

                int orderId;

                try (PreparedStatement statement = connection.prepareStatement(
                        insertOrder, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, employeeId);
                    statement.setString(2, tableId.trim());
                    statement.setString(3, note);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không tạo được mã đơn hàng");
                        }

                        orderId = keys.getInt(1);
                    }
                }

                // 4. Thêm chi tiết đơn hàng.
                insertDetails(connection, orderId, details);

                // 5. Cập nhật trạng thái bàn.
                updateTableStatus(connection, tableId.trim(), "Đang sử dụng");

                connection.commit();

                return orderId;

            } catch (SQLException | RuntimeException exception) {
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

    // 3. CẬP NHẬT TRẠNG THÁI ĐƠN HÀNG
    public void updateStatus(int orderId, String status) throws SQLException {

        if (status == null || status.isBlank()) {
            throw new SQLException("Trạng thái đơn hàng không được để trống");
        }

        String newStatus = status.trim();

        // Không cho phép dùng updateStatus để xác nhận thanh toán.
        if ("Đã thanh toán".equalsIgnoreCase(newStatus)) {
            throw new SQLException(
                    "Vui lòng sử dụng chức năng thanh toán để xác nhận đơn hàng");
        }

        // Chỉ chấp nhận các trạng thái hiện có trong nghiệp vụ.
        if (!"Chờ thanh toán".equals(newStatus)
                && !"Đang xử lý".equals(newStatus)) {
            throw new SQLException("Trạng thái đơn hàng không hợp lệ");
        }

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // Khóa đơn hàng để tránh cập nhật đồng thời.
                String currentStatus;

                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT TrangThai FROM donhang "
                        + "WHERE MaDonHang = ? FOR UPDATE")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Đơn hàng không tồn tại");
                        }

                        currentStatus = rs.getString("TrangThai");
                    }
                }

                // Không cho phép thay đổi trạng thái đơn đã thanh toán.
                if ("Đã thanh toán".equalsIgnoreCase(currentStatus)) {
                    throw new SQLException(
                            "Không thể thay đổi trạng thái đơn hàng đã thanh toán");
                }

                String sql = "UPDATE donhang SET TrangThai = ? "
                        + "WHERE MaDonHang = ?";

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, newStatus);
                    statement.setInt(2, orderId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Không thể cập nhật trạng thái đơn hàng");
                    }
                }

                connection.commit();

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    // 4. THANH TOÁN ĐƠN HÀNG
    public void payOrder(int orderId, String paymentMethodId) throws SQLException {

        if (paymentMethodId == null || paymentMethodId.isBlank()) {
            throw new SQLException("Vui lòng chọn phương thức thanh toán");
        }

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // 1. Lấy mã bàn của đơn hàng.
                String tableId;

                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT MaBan FROM donhang WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Đơn hàng không tồn tại");
                        }

                        tableId = rs.getString("MaBan");
                    }
                }

                // 2. Khóa bàn trước để thống nhất với create().
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT MaBan FROM ban WHERE MaBan = ? FOR UPDATE")) {

                    statement.setString(1, tableId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Bàn của đơn hàng không tồn tại");
                        }
                    }
                }

                // 3. Khóa lại đơn hàng và kiểm tra thông tin.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT TrangThai, MaBan FROM donhang "
                        + "WHERE MaDonHang = ? FOR UPDATE")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Đơn hàng không còn tồn tại");
                        }

                        if (!tableId.equals(rs.getString("MaBan"))) {
                            throw new SQLException(
                                    "Thông tin bàn của đơn hàng đã thay đổi, vui lòng thử lại");
                        }

                        if ("Đã thanh toán".equalsIgnoreCase(
                                rs.getString("TrangThai"))) {
                            throw new SQLException(
                                    "Đơn hàng này đã được thanh toán");
                        }
                    }
                }

                // 4. Kiểm tra phương thức thanh toán.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM phuongthucthanhtoan "
                        + "WHERE MaPhuongThuc = ?")) {

                    statement.setString(1, paymentMethodId.trim());

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Phương thức thanh toán không hợp lệ");
                        }
                    }
                }

                // 5. Tính tổng tiền và kiểm tra đơn hàng có sản phẩm.
                BigDecimal total;
                int detailCount;

                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT COUNT(*) AS SoChiTiet, "
                        + "COALESCE(SUM(ThanhTien), 0) AS TongTien "
                        + "FROM chitiet_donhang WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();

                        detailCount = rs.getInt("SoChiTiet");
                        total = rs.getBigDecimal("TongTien");
                    }
                }

                if (detailCount == 0) {
                    throw new SQLException("Đơn hàng chưa có sản phẩm");
                }

                if (total == null
                        || total.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new SQLException("Tổng tiền đơn hàng không hợp lệ");
                }

                // 6. Tạo hóa đơn mới.
                String invoiceId = "HD" + String.format("%06d", orderId);

                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO hoadon "
                        + "(MaHoaDon, MaDonHang, MaPhuongThuc, TongTien, TrangThai) "
                        + "VALUES (?, ?, ?, ?, 'Đã thanh toán')")) {

                    statement.setString(1, invoiceId);
                    statement.setInt(2, orderId);
                    statement.setString(3, paymentMethodId.trim());
                    statement.setBigDecimal(4, total);

                    statement.executeUpdate();
                }

                // 7. Cập nhật trạng thái đơn hàng.
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE donhang SET TrangThai = 'Đã thanh toán' "
                        + "WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Không thể cập nhật trạng thái đơn hàng");
                    }
                }

                // 8. Cập nhật trạng thái bàn theo các đơn hàng còn lại.
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ban SET TrangThai = CASE "
                        + "WHEN EXISTS ("
                        + "SELECT 1 FROM donhang "
                        + "WHERE MaBan = ? AND TrangThai <> 'Đã thanh toán'"
                        + ") THEN 'Đang sử dụng' "
                        + "ELSE 'Trống' END "
                        + "WHERE MaBan = ?")) {

                    statement.setString(1, tableId);
                    statement.setString(2, tableId);
                    statement.executeUpdate();
                }

                // 9. Hoàn tất giao dịch.
                connection.commit();

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    // 5. XÓA ĐƠN HÀNG CHƯA THANH TOÁN
    public void delete(int orderId) throws SQLException {

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // 1. Lấy mã bàn của đơn hàng.
                String tableId;

                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT MaBan FROM donhang WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Đơn hàng không tồn tại");
                        }

                        tableId = rs.getString("MaBan");
                    }
                }

                // 2. Khóa bàn trước để thống nhất với create() và payOrder().
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT MaBan FROM ban WHERE MaBan = ? FOR UPDATE")) {

                    statement.setString(1, tableId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Bàn của đơn hàng không tồn tại");
                        }
                    }
                }

                // 3. Khóa lại đơn hàng và kiểm tra trạng thái.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT TrangThai, MaBan FROM donhang "
                        + "WHERE MaDonHang = ? FOR UPDATE")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Đơn hàng không còn tồn tại");
                        }

                        if (!tableId.equals(rs.getString("MaBan"))) {
                            throw new SQLException(
                                    "Thông tin bàn của đơn hàng đã thay đổi");
                        }

                        if ("Đã thanh toán".equalsIgnoreCase(
                                rs.getString("TrangThai"))) {
                            throw new SQLException(
                                    "Không thể xóa đơn hàng đã thanh toán "
                                    + "để bảo toàn lịch sử hóa đơn");
                        }
                    }
                }

                // 4. Kiểm tra hóa đơn có tồn tại hay không.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM hoadon WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException(
                                    "Đơn hàng đã có hóa đơn, không thể xóa");
                        }
                    }
                }

                // 5. Xóa chi tiết đơn hàng.
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM chitiet_donhang WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);
                    statement.executeUpdate();
                }

                // 6. Xóa đơn hàng.
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM donhang WHERE MaDonHang = ?")) {

                    statement.setInt(1, orderId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Không thể xóa đơn hàng");
                    }
                }

                // 7. Cập nhật trạng thái bàn theo các đơn hàng còn lại.
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE ban SET TrangThai = CASE "
                        + "WHEN EXISTS ("
                        + "SELECT 1 FROM donhang "
                        + "WHERE MaBan = ? AND TrangThai <> 'Đã thanh toán'"
                        + ") THEN 'Đang sử dụng' "
                        + "ELSE 'Trống' END "
                        + "WHERE MaBan = ?")) {

                    statement.setString(1, tableId);
                    statement.setString(2, tableId);
                    statement.executeUpdate();
                }

                // 8. Hoàn tất giao dịch.
                connection.commit();

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    // 6. TÍNH TỔNG DOANH THU
    public BigDecimal getRevenue(LocalDate from, LocalDate to)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(hd.TongTien), 0) "
                + "FROM hoadon hd "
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

    // 7. ĐẾM SỐ ĐƠN HÀNG ĐÃ THANH TOÁN
    public int countPaidOrders(LocalDate from, LocalDate to)
            throws SQLException {

        String sql = "SELECT COUNT(*) "
                + "FROM hoadon hd "
                + "JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "WHERE hd.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));

            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // 8. THỐNG KÊ DOANH THU THEO NGÀY
    public Map<LocalDate, BigDecimal> getDailyRevenue(
            LocalDate from, LocalDate to) throws SQLException {

        Map<LocalDate, BigDecimal> result = new LinkedHashMap<>();

        String sql = "SELECT DATE(dh.NgayTao) AS Ngay, "
                + "SUM(hd.TongTien) AS DoanhThu "
                + "FROM hoadon hd "
                + "JOIN donhang dh ON dh.MaDonHang = hd.MaDonHang "
                + "WHERE hd.TrangThai = 'Đã thanh toán' "
                + "AND DATE(dh.NgayTao) BETWEEN ? AND ? "
                + "GROUP BY DATE(dh.NgayTao) "
                + "ORDER BY Ngay";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(from));
            statement.setDate(2, Date.valueOf(to));

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.put(
                            rs.getDate("Ngay").toLocalDate(),
                            rs.getBigDecimal("DoanhThu")
                    );
                }
            }
        }

        return result;
    }

    // 9. TOP 10 SẢN PHẨM BÁN CHẠY
    public Map<String, Integer> getTopProducts(
            LocalDate from, LocalDate to) throws SQLException {

        Map<String, Integer> result = new LinkedHashMap<>();

        String sql = "SELECT sp.TenSanPham, SUM(ct.SoLuong) AS SoLuong "
                + "FROM chitiet_donhang ct "
                + "JOIN donhang dh ON dh.MaDonHang = ct.MaDonHang "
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
                while (rs.next()) {
                    result.put(
                            rs.getString("TenSanPham"),
                            rs.getInt("SoLuong")
                    );
                }
            }
        }

        return result;
    }

    // 10. THÊM CHI TIẾT ĐƠN HÀNG
    private void insertDetails(Connection connection, int orderId,
                               List<ChiTietDonHang> details) throws SQLException {

        String sql = "INSERT INTO chitiet_donhang "
                + "(MaCTDH, MaDonHang, MaSanPham, SoLuong, DonGia, ThanhTien) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            int sequence = 1;

            for (ChiTietDonHang detail : details) {

                BigDecimal total = detail.getDonGia().multiply(
                        BigDecimal.valueOf(detail.getSoLuong()));

                statement.setString(
                        1,
                        "CT" + orderId + "-" + String.format("%02d", sequence++)
                );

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

    // 11. CẬP NHẬT TRẠNG THÁI BÀN
    private void updateTableStatus(Connection connection,
                                   String tableId, String status)
            throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE ban SET TrangThai = ? WHERE MaBan = ?")) {

            statement.setString(1, status);
            statement.setString(2, tableId);

            statement.executeUpdate();
        }
    }

    // 12. CHUYỂN DỮ LIỆU RESULTSET THÀNH ĐỐI TƯỢNG DONHANG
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
