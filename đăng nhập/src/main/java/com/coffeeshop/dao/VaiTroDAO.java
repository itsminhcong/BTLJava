package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.VaiTro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class VaiTroDAO {

    public Optional<VaiTro> findById(String maVaiTro) throws SQLException {
        String sql = "SELECT MaVaiTro, TenVaiTro, MoTa FROM vaitro WHERE MaVaiTro = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maVaiTro);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                VaiTro vaiTro = new VaiTro();
                vaiTro.setMaVaiTro(rs.getString("MaVaiTro"));
                vaiTro.setTenVaiTro(rs.getString("TenVaiTro"));
                vaiTro.setMoTa(rs.getString("MoTa"));
                return Optional.of(vaiTro);
            }
        }
    }
}
