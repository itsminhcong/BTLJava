
package com.coffeeshop.dao;

import com.coffeeshop.config.DatabaseConfig;
import com.coffeeshop.model.SanPham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {

    // Lấy toàn bộ sản phẩm
    public List<SanPham> findAll() throws SQLException {
        List<SanPham> result = new ArrayList<>();

        String sql = "SELECT MaSanPham, MaDanhMuc, TenSanPham, "
                + "DonGia, TrangThai, MoTa, HinhAnh "
                + "FROM sanpham ORDER BY MaSanPham DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                result.add(mapResult(rs));
            }
        }

        return result;
    }

    // Lấy sản phẩm đang kinh doanh
    public List<SanPham> findAvailable() throws SQLException {
        List<SanPham> result = new ArrayList<>();

        String sql = "SELECT MaSanPham, MaDanhMuc, TenSanPham, "
                + "DonGia, TrangThai, MoTa, HinhAnh "
                + "FROM sanpham WHERE TrangThai = ? "
                + "ORDER BY TenSanPham";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "Đang bán");

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(mapResult(rs));
                }
            }
        }

        return result;
    }

    // Tìm sản phẩm theo mã
    public SanPham findById(int maSanPham) throws SQLException {
        String sql = "SELECT MaSanPham, MaDanhMuc, TenSanPham, "
                + "DonGia, TrangThai, MoTa, HinhAnh "
                + "FROM sanpham WHERE MaSanPham = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, maSanPham);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResult(rs);
                }
            }
        }

        return null;
    }

    // Thêm sản phẩm
    public int insert(SanPham product) throws SQLException {
        String sql = "INSERT INTO sanpham "
                + "(MaDanhMuc, TenSanPham, DonGia, TrangThai, MoTa, HinhAnh) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            setProductParameters(statement, product);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Không thể lấy mã sản phẩm vừa tạo.");
    }

    // Cập nhật sản phẩm
    public boolean update(SanPham product) throws SQLException {
        String sql = "UPDATE sanpham SET MaDanhMuc = ?, TenSanPham = ?, "
                + "DonGia = ?, TrangThai = ?, MoTa = ?, HinhAnh = ? "
                + "WHERE MaSanPham = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setProductParameters(statement, product);
            statement.setInt(7, product.getMaSanPham());

            return statement.executeUpdate() > 0;
        }
    }

    // Cập nhật trạng thái kinh doanh
    public boolean updateStatus(int maSanPham, String trangThai)
            throws SQLException {

        String sql = "UPDATE sanpham SET TrangThai = ? "
                + "WHERE MaSanPham = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, trangThai);
            statement.setInt(2, maSanPham);

            return statement.executeUpdate() > 0;
        }
    }

    // Xóa sản phẩm vật lý
    public boolean delete(int maSanPham) throws SQLException {
        String sql = "DELETE FROM sanpham WHERE MaSanPham = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, maSanPham);

            return statement.executeUpdate() > 0;
        }
    }

    // Ánh xạ dữ liệu từ ResultSet sang Model
    private SanPham mapResult(ResultSet rs) throws SQLException {
        SanPham product = new SanPham();

        product.setMaSanPham(rs.getInt("MaSanPham"));
        product.setMaDanhMuc(rs.getString("MaDanhMuc"));
        product.setTenSanPham(rs.getString("TenSanPham"));
        product.setDonGia(rs.getBigDecimal("DonGia"));
        product.setTrangThai(rs.getString("TrangThai"));
        product.setMoTa(rs.getString("MoTa"));
        product.setHinhAnh(rs.getString("HinhAnh"));

        return product;
    }

    // Gán tham số cho câu lệnh thêm và sửa
    private void setProductParameters(
            PreparedStatement statement, SanPham product)
            throws SQLException {

        statement.setString(1, product.getMaDanhMuc());
        statement.setString(2, product.getTenSanPham());
        statement.setBigDecimal(3, product.getDonGia());
        statement.setString(4, product.getTrangThai());
        statement.setString(5, product.getMoTa());
        statement.setString(6, product.getHinhAnh());
    }
}
