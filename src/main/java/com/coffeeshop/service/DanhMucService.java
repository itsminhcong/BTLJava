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

    public String generateNextId() throws SQLException {
        return danhMucDAO.generateNextId();
    }

    public void create(DanhMuc danhMuc) throws SQLException {
        validate(danhMuc);
        if (danhMucDAO.existsById(danhMuc.getMaDanhMuc())) {
            throw new IllegalArgumentException("Mã danh mục '" + danhMuc.getMaDanhMuc() + "' đã tồn tại.");
        }
        danhMucDAO.insert(danhMuc);
    }

    public void update(DanhMuc danhMuc) throws SQLException {
        validate(danhMuc);
        if (!danhMucDAO.existsById(danhMuc.getMaDanhMuc())) {
            throw new IllegalArgumentException("Không tìm thấy danh mục cần cập nhật.");
        }
        danhMucDAO.update(danhMuc);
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
        danhMuc.setTenDanhMuc(ten);
    }
}
