package com.coffeeshop.model;

import java.util.Objects;

public class DanhMuc {
    private String maDanhMuc;
    private String tenDanhMuc;
    private String moTa;

    public DanhMuc() {
    }

    public DanhMuc(String maDanhMuc, String tenDanhMuc, String moTa) {
        this.maDanhMuc = maDanhMuc;
        this.tenDanhMuc = tenDanhMuc;
        this.moTa = moTa;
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    @Override
    public String toString() {
        return tenDanhMuc != null ? tenDanhMuc : maDanhMuc;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DanhMuc other && Objects.equals(maDanhMuc, other.maDanhMuc);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(maDanhMuc);
    }
}
