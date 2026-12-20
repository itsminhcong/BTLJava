package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.Ban;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BanDAO {
    public List<Ban> findAll() throws SQLException {
        List<Ban> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT MaBan, TenBan, SucChua, TrangThai FROM ban ORDER BY MaBan");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Ban table = new Ban();
                table.setMaBan(rs.getString("MaBan"));
                table.setTenBan(rs.getString("TenBan"));
                table.setSucChua(rs.getInt("SucChua"));
                table.setTrangThai(rs.getString("TrangThai"));
                result.add(table);
            }
        }
        return result;
    }

    public List<Ban> findAvailable() throws SQLException {
        List<Ban> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT MaBan, TenBan, SucChua, TrangThai FROM ban "
                             + "WHERE TrangThai = 'Trống' ORDER BY MaBan");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public void insert(Ban ban) throws SQLException {
        String sql = "INSERT INTO ban (MaBan, TenBan, SucChua, TrangThai) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ban.getMaBan());
            statement.setString(2, ban.getTenBan());
            statement.setInt(3, ban.getSucChua());
            statement.setString(4, ban.getTrangThai());
            statement.executeUpdate();
        }
    }

    public void update(Ban ban) throws SQLException {
        if (!existsById(ban.getMaBan())) {
            throw new SQLException("Không tìm thấy bàn cần cập nhật.");
        }
        String sql = "UPDATE ban SET TenBan = ?, SucChua = ?, TrangThai = ? WHERE MaBan = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, ban.getTenBan());
            statement.setInt(2, ban.getSucChua());
            statement.setString(3, ban.getTrangThai());
            statement.setString(4, ban.getMaBan());
            statement.executeUpdate();
        }
    }

    public boolean existsById(String tableId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM ban WHERE MaBan = ?")) {
            statement.setString(1, tableId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasOrders(String tableId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM donhang WHERE MaBan = ? LIMIT 1")) {
            statement.setString(1, tableId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasUnpaidOrders(String tableId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM donhang WHERE MaBan = ? "
                             + "AND TrangThai <> 'Đã thanh toán' LIMIT 1")) {
            statement.setString(1, tableId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void delete(String tableId) throws SQLException {
        if (hasOrders(tableId)) {
            throw new SQLException("Không thể xóa bàn đã có đơn hàng.");
        }
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM ban WHERE MaBan = ?")) {
            statement.setString(1, tableId);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy bàn cần xóa.");
            }
        }
    }

    private Ban mapRow(ResultSet rs) throws SQLException {
        Ban table = new Ban();
        table.setMaBan(rs.getString("MaBan"));
        table.setTenBan(rs.getString("TenBan"));
        table.setSucChua(rs.getInt("SucChua"));
        table.setTrangThai(rs.getString("TrangThai"));
        return table;
    }
}
