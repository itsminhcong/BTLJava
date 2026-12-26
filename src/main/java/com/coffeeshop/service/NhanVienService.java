package com.coffeeshop.service;

import com.coffeeshop.dao.NhanVienDAO;
import com.coffeeshop.dao.TaiKhoanDAO;
import com.coffeeshop.dao.VaiTroDAO;
import com.coffeeshop.model.NhanVien;
import com.coffeeshop.model.TaiKhoan;
import com.coffeeshop.model.VaiTro;
import com.coffeeshop.utils.PasswordUtil;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NhanVienService {
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final VaiTroDAO vaiTroDAO = new VaiTroDAO();

    public List<NhanVien> findAll() throws SQLException {
        return nhanVienDAO.findAll();
    }

    public List<NhanVien> findActive() throws SQLException {
        return nhanVienDAO.findActive();
    }

    public List<VaiTro> findAllRoles() throws SQLException {
        return vaiTroDAO.findAll();
    }

    public String generateNextEmployeeId() throws SQLException {
        return nhanVienDAO.generateNextId();
    }

    public void createEmployee(NhanVien nhanVien,
                               boolean createAccount,
                               String tenTaiKhoan,
                               String matKhau,
                               String maVaiTro)
            throws SQLException, GeneralSecurityException {
        validateEmployeeData(nhanVien, true);

        if (nhanVienDAO.existsById(nhanVien.getMaNhanVien())) {
            throw new IllegalArgumentException("Mã nhân viên '" + nhanVien.getMaNhanVien() + "' đã tồn tại.");
        }

        TaiKhoan taiKhoan = null;
        if (createAccount) {
            taiKhoan = buildValidatedAccount(tenTaiKhoan, matKhau, maVaiTro, nhanVien.getTrangThai());
        }

        nhanVienDAO.createWithOptionalAccount(nhanVien, taiKhoan);
    }

    public void updateEmployee(NhanVien nhanVien, String maVaiTro, Integer trangThaiTaiKhoan)
            throws SQLException {
        validateEmployeeData(nhanVien, false);

        if (!nhanVienDAO.existsById(nhanVien.getMaNhanVien())) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên cần cập nhật.");
        }

        nhanVienDAO.updateWithOptionalAccountRole(nhanVien, maVaiTro, trangThaiTaiKhoan);
    }

    public void assignAccount(NhanVien nhanVien, String tenTaiKhoan, String matKhau, String maVaiTro)
            throws SQLException, GeneralSecurityException {
        if (nhanVien == null || nhanVien.getMaNhanVien() == null || nhanVien.getMaNhanVien().isBlank()) {
            throw new IllegalArgumentException("Nhân viên không hợp lệ.");
        }
        if (nhanVien.getMaTaiKhoan() != null && !nhanVien.getMaTaiKhoan().isBlank()) {
            throw new IllegalArgumentException("Nhân viên này đã có tài khoản đăng nhập.");
        }
        TaiKhoan taiKhoan = buildValidatedAccount(tenTaiKhoan, matKhau, maVaiTro, nhanVien.getTrangThai());
        nhanVienDAO.assignAccount(nhanVien.getMaNhanVien(), taiKhoan);
    }

    public void updateStatus(NhanVien nhanVien, String newStatus, boolean syncAccountStatus)
            throws SQLException {
        if (nhanVien == null || nhanVien.getMaNhanVien() == null) {
            throw new IllegalArgumentException("Nhân viên không hợp lệ.");
        }
        if (!"Đang làm".equals(newStatus) && !"Nghỉ việc".equals(newStatus)) {
            throw new IllegalArgumentException("Trạng thái nhân viên không hợp lệ.");
        }
        nhanVienDAO.updateStatus(
                nhanVien.getMaNhanVien(),
                nhanVien.getMaTaiKhoan(),
                newStatus,
                syncAccountStatus);
    }

    private TaiKhoan buildValidatedAccount(String tenTaiKhoan,
                                           String matKhau,
                                           String maVaiTro,
                                           String trangThaiNhanVien)
            throws SQLException, GeneralSecurityException {
        String cleanUsername = tenTaiKhoan == null ? "" : tenTaiKhoan.trim();
        if (cleanUsername.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên tài khoản.");
        }
        if (!cleanUsername.matches("[A-Za-z0-9._-]{4,50}")) {
            throw new IllegalArgumentException("Tên tài khoản phải dài 4–50 ký tự (chữ, số, ., _, -).");
        }
        if (taiKhoanDAO.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("Tên tài khoản '" + cleanUsername + "' đã được sử dụng.");
        }
        if (matKhau == null || matKhau.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (maVaiTro == null || maVaiTro.isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn vai trò cho tài khoản.");
        }

        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaVaiTro(maVaiTro);
        taiKhoan.setTenTaiKhoan(cleanUsername);
        taiKhoan.setMatKhau(PasswordUtil.hash(matKhau));
        taiKhoan.setTrangThai("Đang làm".equals(trangThaiNhanVien) ? 1 : 0);
        return taiKhoan;
    }

    private void validateEmployeeData(NhanVien nhanVien, boolean isCreate) {
        if (nhanVien == null) {
            throw new IllegalArgumentException("Dữ liệu nhân viên không hợp lệ.");
        }

        String maNhanVien = nhanVien.getMaNhanVien() == null ? "" : nhanVien.getMaNhanVien().trim();
        if (maNhanVien.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã nhân viên.");
        }
        if (isCreate && !maNhanVien.matches("[A-Za-z0-9_-]{2,50}")) {
            throw new IllegalArgumentException("Mã nhân viên chỉ gồm chữ, số, '-' hoặc '_'.");
        }
        nhanVien.setMaNhanVien(maNhanVien);

        String hoTen = nhanVien.getHoTen() == null ? "" : nhanVien.getHoTen().trim();
        if (hoTen.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập họ tên nhân viên.");
        }
        nhanVien.setHoTen(hoTen);

        if (nhanVien.getGioiTinh() == null || nhanVien.getGioiTinh().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn giới tính.");
        }

        if (nhanVien.getNgaySinh() != null && nhanVien.getNgaySinh().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh không được lớn hơn ngày hiện tại.");
        }

        if (nhanVien.getSdt() != null && !nhanVien.getSdt().isBlank()) {
            String phone = nhanVien.getSdt().trim();
            if (!phone.matches("0\\d{9,10}")) {
                throw new IllegalArgumentException("Số điện thoại không hợp lệ (bắt đầu bằng 0, gồm 10–11 chữ số).");
            }
            nhanVien.setSdt(phone);
        }

        if (nhanVien.getNgayVaoLam() == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày vào làm.");
        }

        if (nhanVien.getNgaySinh() != null && nhanVien.getNgayVaoLam().isBefore(nhanVien.getNgaySinh())) {
            throw new IllegalArgumentException("Ngày vào làm không được trước ngày sinh.");
        }

        if (nhanVien.getTrangThai() == null || nhanVien.getTrangThai().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn trạng thái làm việc.");
        }
    }
}
