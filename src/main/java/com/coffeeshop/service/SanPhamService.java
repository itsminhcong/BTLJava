package com.coffeeshop.service;

import com.coffeeshop.dao.DanhMucDAO;
import com.coffeeshop.dao.SanPhamDAO;
import com.coffeeshop.model.SanPham;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SanPhamService {
    public static final String DANG_BAN = "Đang bán";
    public static final String NGUNG_KINH_DOANH = "Ngừng kinh doanh";
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999999999");

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    public List<SanPham> findAll() throws SQLException {
        return sanPhamDAO.findAll();
    }

    public List<SanPham> findAvailable() throws SQLException {
        return sanPhamDAO.findAvailable();
    }

    public SanPham findById(int maSanPham) throws SQLException {
        if (maSanPham <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }
        return sanPhamDAO.findById(maSanPham);
    }

    // ---- Màn hình Thực đơn: thêm/sửa có hình ảnh ----

    public int create(SanPham sanPham) throws SQLException {
        validateProduct(sanPham);
        requireStatus(sanPham.getTrangThai());
        checkCategoryAndName(sanPham);
        return sanPhamDAO.insert(sanPham);
    }

    public boolean update(SanPham sanPham) throws SQLException {
        validateProduct(sanPham);
        requireStatus(sanPham.getTrangThai());
        if (sanPham.getMaSanPham() <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }
        checkCategoryAndName(sanPham);
        return sanPhamDAO.update(sanPham);
    }

    // ---- Module Kho/Nguyên liệu: cập nhật không đụng tới hình ảnh ----

    public void updateProduct(SanPham sanPham) throws SQLException {
        validateProduct(sanPham);
        sanPhamDAO.updateInfo(sanPham);
    }

    public boolean updateStatus(int maSanPham, String trangThai) throws SQLException {
        if (maSanPham <= 0) {
            throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
        }
        requireStatus(trangThai);
        return sanPhamDAO.updateStatus(maSanPham, trangThai);
    }

    public boolean existsInOrderDetails(int maSanPham) throws SQLException {
        return sanPhamDAO.existsInOrderDetails(maSanPham);
    }

    /**
     * Kiểm tra dữ liệu cơ bản. Không bắt buộc có trạng thái (module Kho gán trạng thái sau khi kiểm tra).
     */
    public void validateProduct(SanPham sanPham) {
        if (sanPham == null) {
            throw new IllegalArgumentException("Dữ liệu sản phẩm không hợp lệ.");
        }
        String ten = sanPham.getTenSanPham() == null ? "" : sanPham.getTenSanPham().trim();
        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên sản phẩm / nguyên liệu.");
        }
        if (ten.length() > 100) {
            throw new IllegalArgumentException("Tên sản phẩm không được vượt quá 100 ký tự.");
        }
        sanPham.setTenSanPham(ten);

        if (sanPham.getMaDanhMuc() == null || sanPham.getMaDanhMuc().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục.");
        }
        sanPham.setMaDanhMuc(sanPham.getMaDanhMuc().trim());

        BigDecimal gia = sanPham.getDonGia();
        if (gia == null || gia.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 0.");
        }
        if (gia.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Đơn giá quá lớn.");
        }
        if (sanPham.getTrangThai() != null) {
            requireStatus(sanPham.getTrangThai());
        }
        if (sanPham.getHinhAnh() != null && sanPham.getHinhAnh().length() > 500) {
            throw new IllegalArgumentException("Đường dẫn hình ảnh không được vượt quá 500 ký tự.");
        }
    }

    private void requireStatus(String trangThai) {
        if (!DANG_BAN.equals(trangThai) && !NGUNG_KINH_DOANH.equals(trangThai)) {
            throw new IllegalArgumentException("Trạng thái sản phẩm không hợp lệ.");
        }
    }

    private void checkCategoryAndName(SanPham sanPham) throws SQLException {
        if (danhMucDAO.findById(sanPham.getMaDanhMuc()) == null) {
            throw new IllegalArgumentException("Danh mục sản phẩm không tồn tại.");
        }
        if (sanPhamDAO.existsByName(sanPham.getTenSanPham(), sanPham.getMaDanhMuc(),
                sanPham.getMaSanPham())) {
            throw new IllegalArgumentException(
                    "Sản phẩm \"" + sanPham.getTenSanPham() + "\" đã có trong danh mục này.");
        }
    }
}
