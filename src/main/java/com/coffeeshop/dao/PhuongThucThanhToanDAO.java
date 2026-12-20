package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.PhuongThucThanhToan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PhuongThucThanhToanDAO {

    // Lấy toàn bộ phương thức thanh toán
    public List<PhuongThucThanhToan> findAll() throws SQLException {
        List<PhuongThucThanhToan> result = new ArrayList<>();

        String sql = "SELECT MaPhuongThuc, TenPhuongThuc, MoTa "
                + "FROM phuongthucthanhtoan ORDER BY MaPhuongThuc";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                PhuongThucThanhToan method = mapResult(rs);
                result.add(method);
            }
        }

        return result;
    }

    // Tìm phương thức thanh toán theo mã
    public PhuongThucThanhToan findById(String maPhuongThuc)
            throws SQLException {

        String sql = "SELECT MaPhuongThuc, TenPhuongThuc, MoTa "
                + "FROM phuongthucthanhtoan WHERE MaPhuongThuc = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, maPhuongThuc);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResult(rs);
                }
            }
        }

        return null;
    }

    // Chuyển dữ liệu ResultSet thành Model
    private PhuongThucThanhToan mapResult(ResultSet rs)
            throws SQLException {

        PhuongThucThanhToan method = new PhuongThucThanhToan();

        method.setMaPhuongThuc(rs.getString("MaPhuongThuc"));
        method.setTenPhuongThuc(rs.getString("TenPhuongThuc"));
        method.setMoTa(rs.getString("MoTa"));

        return method;
    }
}
