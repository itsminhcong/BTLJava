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
}
