package com.coffeeshop.service;

import com.coffeeshop.dao.SanPhamDAO;
import com.coffeeshop.model.SanPham;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SanPhamService {
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();

    public List<SanPham> findAll() throws SQLException {
        return sanPhamDAO.findAll();
    }

    public List<SanPham> findAvailable() throws SQLException {
        return sanPhamDAO.findAvailable();
    }

    public void updateProduct(SanPham sanPham) throws SQLException {
        validateProduct(sanPham);
        sanPhamDAO.update(sanPham);
    }

    public void updateStatus(int maSanPham, String trangThai) throws SQLException {
        if (!"Đang bán".equals(trangThai) && !"Ngừng kinh doanh".equals(trangThai)) {
            throw new IllegalArgumentException("Trạng thái sản phẩm không hợp lệ.");
        }
        sanPhamDAO.updateStatus(maSanPham, trangThai);
    }

    public boolean existsInOrderDetails(int maSanPham) throws SQLException {
        return sanPhamDAO.existsInOrderDetails(maSanPham);
    }

    public void validateProduct(SanPham sanPham) {
        if (sanPham == null) {
            throw new IllegalArgumentException("Dữ liệu sản phẩm không hợp lệ.");
        }
        String ten = sanPham.getTenSanPham() == null ? "" : sanPham.getTenSanPham().trim();
        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên sản phẩm / nguyên liệu.");
        }
        sanPham.setTenSanPham(ten);

        if (sanPham.getMaDanhMuc() == null || sanPham.getMaDanhMuc().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục.");
        }

        if (sanPham.getDonGia() == null || sanPham.getDonGia().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 0.");
        }
    }
}
