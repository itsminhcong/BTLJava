package com.coffeeshop.model;

public class TaiKhoan {
    public static final int TRANG_THAI_HOAT_DONG = 1;

    private String maTaiKhoan;
    private String maVaiTro;
    private String tenVaiTro;
    private String tenTaiKhoan;
    private String matKhau;
    private int trangThai;
    private String hoTen;

    public TaiKhoan() {
    }

    public TaiKhoan(String maTaiKhoan, String maVaiTro, String tenTaiKhoan, String matKhau, int trangThai) {
        this.maTaiKhoan = maTaiKhoan;
        this.maVaiTro = maVaiTro;
        this.tenTaiKhoan = tenTaiKhoan;
        this.matKhau = matKhau;
        this.trangThai = trangThai;
    }

    public String getMaTaiKhoan() {
        return maTaiKhoan;
    }

    public void setMaTaiKhoan(String maTaiKhoan) {
        this.maTaiKhoan = maTaiKhoan;
    }

    public String getMaVaiTro() {
        return maVaiTro;
    }

    public void setMaVaiTro(String maVaiTro) {
        this.maVaiTro = maVaiTro;
    }

    public String getTenVaiTro() {
        return tenVaiTro;
    }

    public void setTenVaiTro(String tenVaiTro) {
        this.tenVaiTro = tenVaiTro;
    }

    public String getTenTaiKhoan() {
        return tenTaiKhoan;
    }

    public void setTenTaiKhoan(String tenTaiKhoan) {
        this.tenTaiKhoan = tenTaiKhoan;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public int getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(int trangThai) {
        this.trangThai = trangThai;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public boolean isHoatDong() {
        return trangThai == TRANG_THAI_HOAT_DONG;
    }

    /** Không để lộ mật khẩu qua log. */
    @Override
    public String toString() {
        return "TaiKhoan{" + maTaiKhoan + ", " + tenTaiKhoan + ", " + maVaiTro + "}";
    }
}
