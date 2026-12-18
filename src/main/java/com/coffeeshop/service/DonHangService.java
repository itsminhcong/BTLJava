package com.coffeeshop.service;

import com.coffeeshop.dao.ChiTietDonHangDAO;
import com.coffeeshop.dao.DonHangDAO;
import com.coffeeshop.model.ChiTietDonHang;
import com.coffeeshop.model.DonHang;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DonHangService {
    private final DonHangDAO orderDao = new DonHangDAO();
    private final ChiTietDonHangDAO detailDao = new ChiTietDonHangDAO();

    public List<DonHang> findAll() throws SQLException { return orderDao.findAll(); }
    public List<ChiTietDonHang> findDetails(int orderId) throws SQLException {
        return detailDao.findByOrder(orderId);
    }
    public int create(String employeeId, String tableId, String note,
                      List<ChiTietDonHang> details) throws SQLException {
        return orderDao.create(employeeId, tableId, note, details);
    }
    public void updateStatus(int orderId, String status) throws SQLException {
        orderDao.updateStatus(orderId, status);
    }
    public void payOrder(int orderId, String paymentMethodId) throws SQLException {
        orderDao.payOrder(orderId, paymentMethodId);
    }
    public void delete(int orderId) throws SQLException { orderDao.delete(orderId); }
    public BigDecimal getRevenue(LocalDate from, LocalDate to) throws SQLException {
        return orderDao.getRevenue(from, to);
    }
    public int countPaidOrders(LocalDate from, LocalDate to) throws SQLException {
        return orderDao.countPaidOrders(from, to);
    }
    public Map<LocalDate, BigDecimal> getDailyRevenue(LocalDate from, LocalDate to) throws SQLException {
        return orderDao.getDailyRevenue(from, to);
    }
    public Map<String, Integer> getTopProducts(LocalDate from, LocalDate to) throws SQLException {
        return orderDao.getTopProducts(from, to);
    }
}
