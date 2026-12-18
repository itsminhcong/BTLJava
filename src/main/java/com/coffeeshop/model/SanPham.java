package com.coffeeshop.model;

import java.math.BigDecimal;

public class SanPham {
    private int maSanPham;
    private String tenSanPham;
    private BigDecimal donGia;
    private String trangThai;

    public SanPham() {}
    public SanPham(int maSanPham, String tenSanPham, BigDecimal donGia) {
        this.maSanPham = maSanPham;
        this.tenSanPham = tenSanPham;
        this.donGia = donGia;
    }
    public int getMaSanPham() { return maSanPham; }
    public void setMaSanPham(int maSanPham) { this.maSanPham = maSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal donGia) { this.donGia = donGia; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    @Override public String toString() { return tenSanPham + " - " + donGia + " đ"; }
}
