package com.coffeeshop.model;

/**
 * Bảng TAIKHOAN. Trường matKhau luôn là chuỗi băm PBKDF2, không bao giờ là mật khẩu gốc.
 * tenVaiTro và hoTen được JOIN thêm từ VAITRO / NHANVIEN để hiển thị.
 */
public class TaiKhoan {
    public static final int TRANG_THAI_HOAT_DONG = 1;

    private String maTaiKhoan;
    private String maVaiTro;
    private String tenTaiKhoan;
    private String matKhau;
    private int trangThai;
    private String tenVaiTro;
    private String hoTen;

    public String getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(String maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }
    public String getMaVaiTro() { return maVaiTro; }
    public void setMaVaiTro(String maVaiTro) { this.maVaiTro = maVaiTro; }
    public String getTenTaiKhoan() { return tenTaiKhoan; }
    public void setTenTaiKhoan(String tenTaiKhoan) { this.tenTaiKhoan = tenTaiKhoan; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }
    public String getTenVaiTro() { return tenVaiTro; }
    public void setTenVaiTro(String tenVaiTro) { this.tenVaiTro = tenVaiTro; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public boolean isHoatDong() { return trangThai == TRANG_THAI_HOAT_DONG; }

    /** Không để lộ hash qua log. */
    @Override
    public String toString() {
        return "TaiKhoan{" + maTaiKhoan + ", " + tenTaiKhoan + ", " + maVaiTro + "}";
    }
}
