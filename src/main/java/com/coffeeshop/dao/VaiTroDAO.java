package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.VaiTro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VaiTroDAO {

    public List<VaiTro> findAll() throws SQLException {
        List<VaiTro> result = new ArrayList<>();
        String sql = "SELECT MaVaiTro, TenVaiTro, MoTa FROM vaitro ORDER BY MaVaiTro";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public VaiTro findById(String maVaiTro) throws SQLException {
        String sql = "SELECT MaVaiTro, TenVaiTro, MoTa FROM vaitro WHERE MaVaiTro = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maVaiTro);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private VaiTro mapRow(ResultSet rs) throws SQLException {
        VaiTro vaiTro = new VaiTro();
        vaiTro.setMaVaiTro(rs.getString("MaVaiTro"));
        vaiTro.setTenVaiTro(rs.getString("TenVaiTro"));
        vaiTro.setMoTa(rs.getString("MoTa"));
        return vaiTro;
    }
}
