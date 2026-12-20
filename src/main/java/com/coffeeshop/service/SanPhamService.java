
package com.coffeeshop.service;

import com.coffeeshop.dao.DanhMucDAO;
import com.coffeeshop.dao.SanPhamDAO;
import com.coffeeshop.model.DanhMuc;
import com.coffeeshop.model.SanPham;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SanPhamService {

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    private static final String DANG_BAN = "Đang bán";
    private static final String NGUNG_BAN = "Ngừng bán";

    // Lấy toàn bộ sản phẩm
    public List<SanPham> findAll() throws SQLException {
        return sanPhamDAO.findAll();
    }

    // Lấy sản phẩm đang kinh doanh
    public List<SanPham> findAvailable() throws SQLException {
        return sanPhamDAO.findAvailable();
    }

    // Tìm sản phẩm theo mã
    public SanPham findById(int maSanPham) throws SQLException {
        if (maSanPham <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }

        return sanPhamDAO.findById(maSanPham);
    }

    // Thêm sản phẩm
    public int create(SanPham product) throws SQLException {
        validateProduct(product);
        return sanPhamDAO.insert(product);
    }

    // Cập nhật sản phẩm
    public boolean update(SanPham product) throws SQLException {
        validateProduct(product);

        if (product.getMaSanPham() <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }

        return sanPhamDAO.update(product);
    }

    // Cập nhật trạng thái kinh doanh
    public boolean updateStatus(int maSanPham, String trangThai)
            throws SQLException {

        if (maSanPham <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }

        if (!DANG_BAN.equals(trangThai)
                && !NGUNG_BAN.equals(trangThai)) {
            throw new IllegalArgumentException("Trạng thái sản phẩm không hợp lệ.");
        }

        return sanPhamDAO.updateStatus(maSanPham, trangThai);
    }

    // Kiểm tra dữ liệu sản phẩm
    private void validateProduct(SanPham product) throws SQLException {

        if (product == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được để trống.");
        }

        if (product.getTenSanPham() == null
                || product.getTenSanPham().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }

        if (product.getTenSanPham().trim().length() > 100) {
            throw new IllegalArgumentException("Tên sản phẩm không được vượt quá 100 ký tự.");
        }

        if (product.getMaDanhMuc() == null
                || product.getMaDanhMuc().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục sản phẩm.");
        }

        DanhMuc category = danhMucDAO.findById(product.getMaDanhMuc());

        if (category == null) {
            throw new IllegalArgumentException("Danh mục sản phẩm không tồn tại.");
        }

        BigDecimal price = product.getDonGia();

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải lớn hơn 0.");
        }

        if (product.getTrangThai() == null
                || (!DANG_BAN.equals(product.getTrangThai())
                && !NGUNG_BAN.equals(product.getTrangThai()))) {
            throw new IllegalArgumentException("Trạng thái sản phẩm không hợp lệ.");
        }

        if (product.getMoTa() != null && product.getMoTa().length() > 65535) {
            throw new IllegalArgumentException("Mô tả sản phẩm quá dài.");
        }

        if (product.getHinhAnh() != null
                && product.getHinhAnh().length() > 500) {
            throw new IllegalArgumentException("Đường dẫn hình ảnh không được vượt quá 500 ký tự.");
        }

        product.setTenSanPham(product.getTenSanPham().trim());
        product.setMaDanhMuc(product.getMaDanhMuc().trim());
    }
}
