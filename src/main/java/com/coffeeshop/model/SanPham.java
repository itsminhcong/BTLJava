package com.coffeeshop.model;

import java.math.BigDecimal;
import java.util.Objects;

public class SanPham {
    private int maSanPham;
    private String maDanhMuc;
    private String tenDanhMuc;
    private String tenSanPham;
    private BigDecimal donGia;
    private String trangThai;
    private String moTa;
    private String hinhAnh;

    public SanPham() {
    }

    public SanPham(int maSanPham, String tenSanPham, BigDecimal donGia) {
        this.maSanPham = maSanPham;
        this.tenSanPham = tenSanPham;
        this.donGia = donGia;
    }

    public int getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(int maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getMaDanhMuc() {
        return maDanhMuc;
    }

    public void setMaDanhMuc(String maDanhMuc) {
        this.maDanhMuc = maDanhMuc;
    }

    public String getTenDanhMuc() {
        return tenDanhMuc;
    }

    public void setTenDanhMuc(String tenDanhMuc) {
        this.tenDanhMuc = tenDanhMuc;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    @Override
    public String toString() {
        return tenSanPham + " - " + donGia + " đ";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SanPham other && maSanPham == other.maSanPham;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maSanPham);
    }
}
