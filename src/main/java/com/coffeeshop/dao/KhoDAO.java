package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.Kho;
import com.coffeeshop.model.SanPham;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class KhoDAO {
    private static final String BASE_SELECT =
            "SELECT k.MaKho, k.MaSanPham, k.SoLuongTon, k.NgayCapNhat, "
                    + "sp.TenSanPham, sp.MaDanhMuc, dm.TenDanhMuc, sp.DonGia, "
                    + "sp.TrangThai AS TrangThaiSanPham, sp.MoTa AS MoTaSanPham "
                    + "FROM kho k "
                    + "INNER JOIN sanpham sp ON k.MaSanPham = sp.MaSanPham "
                    + "LEFT JOIN danhmuc dm ON sp.MaDanhMuc = dm.MaDanhMuc ";

    public List<Kho> findAll() throws SQLException {
        List<Kho> result = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY k.MaKho";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Kho findByMaKho(String maKho) throws SQLException {
        String sql = BASE_SELECT + "WHERE k.MaKho = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, maKho);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public String generateNextId(Connection connection) throws SQLException {
        String sql = "SELECT MaKho FROM kho WHERE MaKho LIKE 'KHO%'";
        int maxNumber = 0;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("MaKho");
                if (id != null && id.length() > 3) {
                    try {
                        int number = Integer.parseInt(id.substring(3));
                        if (number > maxNumber) {
                            maxNumber = number;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("KHO%03d", maxNumber + 1);
    }

    public void createProductWithStock(SanPham sanPham, int soLuongTonBanDau) throws SQLException {
        SanPhamDAO sanPhamDAO = new SanPhamDAO();
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int newProductId = sanPhamDAO.insert(connection, sanPham);
                String newMaKho = generateNextId(connection);

                String sql = "INSERT INTO kho (MaKho, MaSanPham, SoLuongTon, NgayCapNhat) VALUES (?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, newMaKho);
                    statement.setInt(2, newProductId);
                    statement.setInt(3, soLuongTonBanDau);
                    statement.setDate(4, Date.valueOf(LocalDate.now()));
                    statement.executeUpdate();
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

    public void updateStockQuantity(String maKho, int newSoLuongTon) throws SQLException {
        String sql = "UPDATE kho SET SoLuongTon = ?, NgayCapNhat = ? WHERE MaKho = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newSoLuongTon);
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.setString(3, maKho);
            statement.executeUpdate();
        }
    }

    public void importStock(String maKho, int quantityToAdd) throws SQLException {
        String sql = "UPDATE kho SET SoLuongTon = SoLuongTon + ?, NgayCapNhat = ? WHERE MaKho = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantityToAdd);
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.setString(3, maKho);
            statement.executeUpdate();
        }
    }

    private Kho mapRow(ResultSet rs) throws SQLException {
        Kho kho = new Kho();
        kho.setMaKho(rs.getString("MaKho"));
        kho.setMaSanPham(rs.getInt("MaSanPham"));
        kho.setSoLuongTon(rs.getInt("SoLuongTon"));
        Date ngayCapNhat = rs.getDate("NgayCapNhat");
        if (ngayCapNhat != null) {
            kho.setNgayCapNhat(ngayCapNhat.toLocalDate());
        }
        kho.setTenSanPham(rs.getString("TenSanPham"));
        kho.setMaDanhMuc(rs.getString("MaDanhMuc"));
        kho.setTenDanhMuc(rs.getString("TenDanhMuc"));
        kho.setDonGia(rs.getBigDecimal("DonGia"));
        kho.setTrangThaiSanPham(rs.getString("TrangThaiSanPham"));
        kho.setMoTaSanPham(rs.getString("MoTaSanPham"));
        return kho;
    }
}
