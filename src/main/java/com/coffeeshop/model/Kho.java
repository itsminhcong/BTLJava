package com.coffeeshop.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Kho {
    private String maKho;
    private int maSanPham;
    private int soLuongTon;
    private LocalDate ngayCapNhat;

    // Thuộc tính mở rộng khi JOIN với sanpham và danhmuc (dùng cho UC08 - Quản lý nguyên liệu)
    private String tenSanPham;
    private String maDanhMuc;
    private String tenDanhMuc;
    private BigDecimal donGia;
    private String trangThaiSanPham;
    private String moTaSanPham;

    public Kho() {
    }

    public String getMaKho() {
        return maKho;
    }

    public void setMaKho(String maKho) {
        this.maKho = maKho;
    }

    public int getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(int maSanPham) {
        this.maSanPham = maSanPham;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public LocalDate getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(LocalDate ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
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

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getTrangThaiSanPham() {
        return trangThaiSanPham;
    }

    public void setTrangThaiSanPham(String trangThaiSanPham) {
        this.trangThaiSanPham = trangThaiSanPham;
    }

    public String getMoTaSanPham() {
        return moTaSanPham;
    }

    public void setMoTaSanPham(String moTaSanPham) {
        this.moTaSanPham = moTaSanPham;
    }
}
