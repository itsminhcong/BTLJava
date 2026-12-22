package com.coffeeshop.service;

import com.coffeeshop.dao.DanhMucDAO;
import com.coffeeshop.model.DanhMuc;

import java.sql.SQLException;
import java.util.List;

public class DanhMucService {
    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    public List<DanhMuc> findAll() throws SQLException {
        return danhMucDAO.findAll();
    }

    public DanhMuc findById(String maDanhMuc) throws SQLException {
        if (maDanhMuc == null || maDanhMuc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không hợp lệ.");
        }
        return danhMucDAO.findById(maDanhMuc.trim());
    }

    public String generateNextId() throws SQLException {
        return danhMucDAO.generateNextId();
    }

    public void create(DanhMuc danhMuc) throws SQLException {
        validate(danhMuc);
        if (danhMucDAO.existsById(danhMuc.getMaDanhMuc())) {
            throw new IllegalArgumentException("Mã danh mục '" + danhMuc.getMaDanhMuc() + "' đã tồn tại.");
        }
        checkDuplicateName(danhMuc);
        danhMucDAO.insert(danhMuc);
    }

    public boolean update(DanhMuc danhMuc) throws SQLException {
        validate(danhMuc);
        if (!danhMucDAO.existsById(danhMuc.getMaDanhMuc())) {
            throw new IllegalArgumentException("Không tìm thấy danh mục cần cập nhật.");
        }
        checkDuplicateName(danhMuc);
        return danhMucDAO.update(danhMuc);
    }

    public boolean delete(String maDanhMuc) throws SQLException {
        if (maDanhMuc == null || maDanhMuc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không hợp lệ.");
        }
        String ma = maDanhMuc.trim();
        if (danhMucDAO.findById(ma) == null) {
            throw new IllegalArgumentException("Danh mục không tồn tại.");
        }
        int soSanPham = danhMucDAO.countProducts(ma);
        if (soSanPham > 0) {
            throw new IllegalArgumentException("Danh mục đang có " + soSanPham
                    + " sản phẩm. Hãy chuyển hoặc ngừng kinh doanh các sản phẩm đó trước.");
        }
        return danhMucDAO.delete(ma);
    }

    private void checkDuplicateName(DanhMuc danhMuc) throws SQLException {
        if (danhMucDAO.existsByName(danhMuc.getTenDanhMuc(), danhMuc.getMaDanhMuc())) {
            throw new IllegalArgumentException(
                    "Danh mục \"" + danhMuc.getTenDanhMuc() + "\" đã tồn tại.");
        }
    }

    private void validate(DanhMuc danhMuc) {
        if (danhMuc == null) {
            throw new IllegalArgumentException("Dữ liệu danh mục không hợp lệ.");
        }
        String ma = danhMuc.getMaDanhMuc() == null ? "" : danhMuc.getMaDanhMuc().trim();
        if (ma.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã danh mục.");
        }
        if (!ma.matches("[A-Za-z0-9_-]{2,50}")) {
            throw new IllegalArgumentException("Mã danh mục chỉ gồm chữ, số, '-' hoặc '_'.");
        }
        danhMuc.setMaDanhMuc(ma);

        String ten = danhMuc.getTenDanhMuc() == null ? "" : danhMuc.getTenDanhMuc().trim();
        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên danh mục.");
        }
        if (ten.length() > 100) {
            throw new IllegalArgumentException("Tên danh mục không được vượt quá 100 ký tự.");
        }
        danhMuc.setTenDanhMuc(ten);

        if (danhMuc.getMoTa() != null && danhMuc.getMoTa().length() > 255) {
            throw new IllegalArgumentException("Mô tả không được vượt quá 255 ký tự.");
        }
    }
}
