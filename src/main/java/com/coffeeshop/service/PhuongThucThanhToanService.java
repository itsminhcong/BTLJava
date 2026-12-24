package com.coffeeshop.service;

import com.coffeeshop.dao.PhuongThucThanhToanDAO;
import com.coffeeshop.model.PhuongThucThanhToan;

import java.sql.SQLException;
import java.util.List;

public class PhuongThucThanhToanService {

    private final PhuongThucThanhToanDAO phuongThucDAO =
            new PhuongThucThanhToanDAO();

    // Lấy toàn bộ phương thức thanh toán
    public List<PhuongThucThanhToan> findAll() throws SQLException {
        return phuongThucDAO.findAll();
    }

    // Tìm phương thức thanh toán theo mã
    public PhuongThucThanhToan findById(String maPhuongThuc)
            throws SQLException {

        if (maPhuongThuc == null || maPhuongThuc.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Mã phương thức thanh toán không hợp lệ.");
        }

        return phuongThucDAO.findById(maPhuongThuc.trim());
    }
}
