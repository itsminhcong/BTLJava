package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.NhanVien;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {
    public List<NhanVien> findActive() throws SQLException {
        List<NhanVien> result = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT MaNhanVien, HoTen, TrangThai FROM nhanvien "
                             + "WHERE TrangThai = 'Đang làm' ORDER BY HoTen");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                NhanVien employee = new NhanVien();
                employee.setMaNhanVien(rs.getString("MaNhanVien"));
                employee.setHoTen(rs.getString("HoTen"));
                employee.setTrangThai(rs.getString("TrangThai"));
                result.add(employee);
            }
        }
        return result;
    }
}
