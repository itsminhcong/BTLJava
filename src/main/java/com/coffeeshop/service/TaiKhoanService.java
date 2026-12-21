package com.coffeeshop.service;

import com.coffeeshop.dao.TaiKhoanDAO;
import com.coffeeshop.model.TaiKhoan;
import com.coffeeshop.security.AuthResult;
import com.coffeeshop.security.LoginAttemptTracker;
import com.coffeeshop.security.SessionUser;
import com.coffeeshop.utils.PasswordUtil;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Xử lý nghiệp vụ tài khoản và đăng nhập: kiểm tra TAIKHOAN, trạng thái và vai trò (MaVaiTro). */
public class TaiKhoanService {
    private static final System.Logger LOGGER = System.getLogger(TaiKhoanService.class.getName());

    // Khớp độ dài cột TenTaiKhoan varchar(50); giới hạn mật khẩu để tránh bắt server băm chuỗi quá dài.
    static final int MAX_USERNAME_LENGTH = 50;
    static final int MAX_PASSWORD_LENGTH = 128;

    // Một tracker dùng chung cho toàn ứng dụng (mỗi lần new TaiKhoanService không làm mất bộ đếm).
    private static final LoginAttemptTracker SHARED_TRACKER = new LoginAttemptTracker();

    private static volatile String dummyHash;

    private final TaiKhoanDAO taiKhoanDAO;
    private final LoginAttemptTracker tracker;

    public TaiKhoanService() {
        this(new TaiKhoanDAO(), SHARED_TRACKER);
    }

    public TaiKhoanService(TaiKhoanDAO taiKhoanDAO, LoginAttemptTracker tracker) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.tracker = tracker;
    }

    public List<TaiKhoan> findAll() throws SQLException {
        return taiKhoanDAO.findAll();
    }

    public AuthResult authenticate(String tenTaiKhoan, String matKhau) {
        // Luồng phụ 3.1/3.2: bỏ trống thông tin
        String username = tenTaiKhoan == null ? "" : tenTaiKhoan.trim();
        if (username.isEmpty() || matKhau == null || matKhau.isEmpty()) {
            return AuthResult.of(AuthResult.Status.EMPTY_INPUT);
        }
        if (username.length() > MAX_USERNAME_LENGTH || matKhau.length() > MAX_PASSWORD_LENGTH) {
            return AuthResult.of(AuthResult.Status.INVALID_CREDENTIALS);
        }

        String key = username.toLowerCase(Locale.ROOT);
        long locked = tracker.secondsLocked(key);
        if (locked > 0) {
            return AuthResult.lockedOut(locked);
        }

        try {
            Optional<TaiKhoan> found = taiKhoanDAO.findByTenTaiKhoan(username);
            boolean passwordOk = verify(matKhau, found.orElse(null));

            if (!passwordOk) {
                // Luồng phụ 5.1/5.2: thông báo chung, không cho biết sai tên hay sai mật khẩu
                tracker.recordFailure(key);
                long nowLocked = tracker.secondsLocked(key);
                return nowLocked > 0
                        ? AuthResult.lockedOut(nowLocked)
                        : AuthResult.of(AuthResult.Status.INVALID_CREDENTIALS);
            }

            TaiKhoan taiKhoan = found.get();
            tracker.recordSuccess(key);

            // Bước 7: chỉ kiểm tra trạng thái sau khi mật khẩu đúng (không lộ tài khoản bị khóa cho người lạ)
            if (!taiKhoan.isHoatDong()) {
                return AuthResult.of(AuthResult.Status.ACCOUNT_DISABLED);
            }

            return AuthResult.success(new SessionUser(
                    taiKhoan.getMaTaiKhoan(), taiKhoan.getTenTaiKhoan(), taiKhoan.getMaVaiTro(),
                    taiKhoan.getTenVaiTro(), taiKhoan.getHoTen()));
        } catch (SQLException | GeneralSecurityException exception) {
            LOGGER.log(System.Logger.Level.ERROR, "Đăng nhập lỗi hệ thống", exception);
            return AuthResult.of(AuthResult.Status.SYSTEM_ERROR);
        }
    }

    public void resetPassword(String maTaiKhoan, String newPassword)
            throws SQLException, GeneralSecurityException {
        if (maTaiKhoan == null || maTaiKhoan.isBlank()) {
            throw new IllegalArgumentException("Không tìm thấy mã tài khoản.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        String hashedPassword = PasswordUtil.hash(newPassword);
        taiKhoanDAO.updatePassword(maTaiKhoan, hashedPassword);
    }

    public void updateStatus(String maTaiKhoan, int trangThai) throws SQLException {
        if (maTaiKhoan == null || maTaiKhoan.isBlank()) {
            throw new IllegalArgumentException("Không tìm thấy mã tài khoản.");
        }
        taiKhoanDAO.updateStatus(maTaiKhoan, trangThai == 1 ? 1 : 0);
    }

    /**
     * Luôn thực hiện đúng một phép băm PBKDF2, kể cả khi tài khoản không tồn tại,
     * để thời gian phản hồi không tiết lộ tên đăng nhập nào có thật.
     */
    private boolean verify(String matKhau, TaiKhoan taiKhoan) throws GeneralSecurityException {
        if (taiKhoan == null) {
            PasswordUtil.verify(matKhau, dummyHash());
            return false;
        }
        try {
            return PasswordUtil.verify(matKhau, taiKhoan.getMatKhau());
        } catch (IllegalArgumentException invalidFormat) {
            // Mật khẩu trong DB chưa được băm (vd. dữ liệu cũ dạng plaintext) -> từ chối, không so sánh trực tiếp.
            LOGGER.log(System.Logger.Level.ERROR,
                    "Tài khoản {0} có MatKhau không đúng định dạng băm. Hãy chạy PasswordMigration.",
                    taiKhoan.getTenTaiKhoan());
            return false;
        }
    }

    private static String dummyHash() throws GeneralSecurityException {
        String value = dummyHash;
        if (value == null) {
            value = PasswordUtil.hash("khong-ton-tai-" + System.nanoTime());
            dummyHash = value;
        }
        return value;
    }
}
