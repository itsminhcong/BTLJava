
package com.coffeeshop.service;

import com.coffeeshop.dao.DanhMucDAO;
import com.coffeeshop.model.DanhMuc;

import java.sql.SQLException;
import java.util.List;

public class DanhMucService {

    private final DanhMucDAO danhMucDAO = new DanhMucDAO();

    // Lấy toàn bộ danh mục
    public List<DanhMuc> findAll() throws SQLException {
        return danhMucDAO.findAll();
    }

    // Tìm danh mục theo mã
    public DanhMuc findById(String maDanhMuc) throws SQLException {
        if (maDanhMuc == null || maDanhMuc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không hợp lệ.");
        }

        return danhMucDAO.findById(maDanhMuc.trim());
    }

    // Thêm danh mục
    public void create(DanhMuc category) throws SQLException {
        validateCategory(category);

        if (category.getMaDanhMuc() == null
                || category.getMaDanhMuc().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không được để trống.");
        }

        String maDanhMuc = category.getMaDanhMuc().trim();

        if (maDanhMuc.length() > 50) {
            throw new IllegalArgumentException("Mã danh mục không được vượt quá 50 ký tự.");
        }

        if (danhMucDAO.findById(maDanhMuc) != null) {
            throw new IllegalArgumentException("Mã danh mục đã tồn tại.");
        }

        category.setMaDanhMuc(maDanhMuc);
        danhMucDAO.insert(category);
    }

    // Cập nhật danh mục
    public boolean update(DanhMuc category) throws SQLException {
        validateCategory(category);

        if (category.getMaDanhMuc() == null
                || category.getMaDanhMuc().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không hợp lệ.");
        }

        category.setMaDanhMuc(category.getMaDanhMuc().trim());

        if (danhMucDAO.findById(category.getMaDanhMuc()) == null) {
            throw new IllegalArgumentException("Danh mục không tồn tại.");
        }

        return danhMucDAO.update(category);
    }

    // Xóa danh mục
    public boolean delete(String maDanhMuc) throws SQLException {
        if (maDanhMuc == null || maDanhMuc.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không hợp lệ.");
        }

        if (danhMucDAO.findById(maDanhMuc.trim()) == null) {
            throw new IllegalArgumentException("Danh mục không tồn tại.");
        }

        return danhMucDAO.delete(maDanhMuc.trim());
    }

    // Kiểm tra dữ liệu danh mục
    private void validateCategory(DanhMuc category) {

        if (category == null) {
            throw new IllegalArgumentException("Thông tin danh mục không được để trống.");
        }

        if (category.getTenDanhMuc() == null
                || category.getTenDanhMuc().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }

        if (category.getTenDanhMuc().trim().length() > 100) {
            throw new IllegalArgumentException("Tên danh mục không được vượt quá 100 ký tự.");
        }

        if (category.getMoTa() != null
                && category.getMoTa().length() > 255) {
            throw new IllegalArgumentException("Mô tả không được vượt quá 255 ký tự.");
        }

        category.setTenDanhMuc(category.getTenDanhMuc().trim());
    }
}
