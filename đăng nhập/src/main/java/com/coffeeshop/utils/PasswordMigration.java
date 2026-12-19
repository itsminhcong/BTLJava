package com.coffeeshop.utils;

import com.coffeeshop.dao.TaiKhoanDAO;
import com.coffeeshop.model.TaiKhoan;

/**
 * Chạy MỘT LẦN (chuột phải > Run trong IDE) để băm các mật khẩu còn lưu dạng chữ thường
 * trong bảng TAIKHOAN. Tài khoản đã có dạng "pbkdf2$..." sẽ được bỏ qua, nên chạy lại vẫn an toàn.
 * Không in mật khẩu ra màn hình.
 */
public class PasswordMigration {
    public static void main(String[] args) throws Exception {
        TaiKhoanDAO dao = new TaiKhoanDAO();
        int migrated = 0;
        int skipped = 0;
        for (TaiKhoan taiKhoan : dao.findAll()) {
            String current = taiKhoan.getMatKhau();
            if (current != null && current.startsWith("pbkdf2$")) {
                skipped++;
                continue;
            }
            dao.updateMatKhau(taiKhoan.getMaTaiKhoan(), PasswordUtil.hash(current));
            migrated++;
        }
        System.out.println("Đã băm " + migrated + " tài khoản, bỏ qua " + skipped + " tài khoản đã băm.");
    }
}
