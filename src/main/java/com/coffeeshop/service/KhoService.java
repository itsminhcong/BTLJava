package com.coffeeshop.service;

import com.coffeeshop.dao.KhoDAO;
import com.coffeeshop.model.Kho;
import com.coffeeshop.model.SanPham;

import java.sql.SQLException;
import java.util.List;

public class KhoService {
    private final KhoDAO khoDAO = new KhoDAO();
    private final SanPhamService sanPhamService = new SanPhamService();

    public List<Kho> findAll() throws SQLException {
        return khoDAO.findAll();
    }

    public Kho findByMaKho(String maKho) throws SQLException {
        return khoDAO.findByMaKho(maKho);
    }

    public void importStock(String maKho, Integer quantityToAdd) throws SQLException {
        if (maKho == null || maKho.isBlank()) {
            throw new IllegalArgumentException("Mã kho không hợp lệ.");
        }
        if (quantityToAdd == null || quantityToAdd <= 0) {
            throw new IllegalArgumentException("Số lượng nhập kho phải lớn hơn 0.");
        }
        Kho current = khoDAO.findByMaKho(maKho);
        if (current == null) {
            throw new IllegalArgumentException("Không tìm thấy mặt hàng trong kho.");
        }
        khoDAO.importStock(maKho, quantityToAdd);
    }

    public void adjustStock(String maKho, Integer newQuantity) throws SQLException {
        if (maKho == null || maKho.isBlank()) {
            throw new IllegalArgumentException("Mã kho không hợp lệ.");
        }
        if (newQuantity == null || newQuantity < 0) {
            throw new IllegalArgumentException("Số lượng tồn không được nhỏ hơn 0.");
        }
        Kho current = khoDAO.findByMaKho(maKho);
        if (current == null) {
            throw new IllegalArgumentException("Không tìm thấy mặt hàng trong kho.");
        }
        khoDAO.updateStockQuantity(maKho, newQuantity);
    }

    public void createProductWithInitialStock(SanPham sanPham, Integer soLuongTonBanDau)
            throws SQLException {
        sanPhamService.validateProduct(sanPham);
        if (soLuongTonBanDau == null || soLuongTonBanDau < 0) {
            throw new IllegalArgumentException("Số lượng tồn ban đầu không được nhỏ hơn 0.");
        }
        sanPham.setTrangThai("Đang bán");
        khoDAO.createProductWithStock(sanPham, soLuongTonBanDau);
    }

    public void updateProductInfo(SanPham sanPham) throws SQLException {
        sanPhamService.updateProduct(sanPham);
    }

    public void discontinueProduct(int maSanPham) throws SQLException {
        sanPhamService.updateStatus(maSanPham, "Ngừng kinh doanh");
    }

    public void reactivateProduct(int maSanPham) throws SQLException {
        sanPhamService.updateStatus(maSanPham, "Đang bán");
    }

    public boolean isProductUsedInOrders(int maSanPham) throws SQLException {
        return sanPhamService.existsInOrderDetails(maSanPham);
    }
}
