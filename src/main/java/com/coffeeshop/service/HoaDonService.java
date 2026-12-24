package com.coffeeshop.service;

import com.coffeeshop.dao.HoaDonDAO;
import com.coffeeshop.model.HoaDon;

import java.sql.SQLException;
import java.util.List;

public class HoaDonService {

    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

    // Lấy toàn bộ danh sách hóa đơn
    public List<HoaDon> findAll() throws SQLException {
        return hoaDonDAO.findAll();
    }

    // Tìm hóa đơn theo mã
    public HoaDon findById(String maHoaDon) throws SQLException {
        if (maHoaDon == null || maHoaDon.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Mã hóa đơn không được để trống.");
        }

        return hoaDonDAO.findById(maHoaDon.trim());
    }
}
