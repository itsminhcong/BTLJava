package com.coffeeshop.service;

import com.coffeeshop.dao.BanDAO;
import com.coffeeshop.model.Ban;

import java.sql.SQLException;
import java.util.List;

public class BanService {
    private static final String EMPTY = "Trống";
    private static final String IN_USE = "Đang sử dụng";

    private final BanDAO banDao = new BanDAO();

    public List<Ban> findAll() throws SQLException {
        return banDao.findAll();
    }

    public List<Ban> findAvailable() throws SQLException {
        return banDao.findAvailable();
    }

    public void create(Ban ban) throws SQLException {
        validate(ban, true);
        banDao.insert(ban);
    }

    public void update(Ban ban) throws SQLException {
        validate(ban, false);
        if (EMPTY.equals(ban.getTrangThai()) && banDao.hasUnpaidOrders(ban.getMaBan())) {
            throw new IllegalArgumentException("Bàn có đơn chưa thanh toán nên không thể chuyển về trạng thái trống.");
        }
        banDao.update(ban);
    }

    public void delete(String tableId) throws SQLException {
        if (tableId == null || tableId.isBlank()) {
            throw new IllegalArgumentException("Mã bàn không hợp lệ.");
        }
        banDao.delete(tableId);
    }

    private void validate(Ban ban, boolean creating) throws SQLException {
        if (ban == null) {
            throw new IllegalArgumentException("Thông tin bàn không hợp lệ.");
        }
        String tableId = ban.getMaBan() == null ? "" : ban.getMaBan().trim();
        String tableName = ban.getTenBan() == null ? "" : ban.getTenBan().trim();
        if (tableId.isEmpty() || tableId.length() > 50) {
            throw new IllegalArgumentException("Mã bàn không được để trống và tối đa 50 ký tự.");
        }
        if (tableName.isEmpty() || tableName.length() > 50) {
            throw new IllegalArgumentException("Tên bàn không được để trống và tối đa 50 ký tự.");
        }
        if (ban.getSucChua() < 1) {
            throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");
        }
        if (!EMPTY.equals(ban.getTrangThai()) && !IN_USE.equals(ban.getTrangThai())) {
            throw new IllegalArgumentException("Trạng thái bàn không hợp lệ.");
        }
        ban.setMaBan(tableId);
        ban.setTenBan(tableName);
        if (creating && banDao.existsById(tableId)) {
            throw new IllegalArgumentException("Mã bàn đã tồn tại.");
        }
    }
}
