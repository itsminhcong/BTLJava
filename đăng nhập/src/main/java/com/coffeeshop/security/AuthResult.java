package com.coffeeshop.security;

/** Kết quả của một lần đăng nhập. */
public record AuthResult(Status status, SessionUser user, long retryAfterSeconds) {

    public enum Status {
        SUCCESS,
        EMPTY_INPUT,          // luồng phụ 3.2
        INVALID_CREDENTIALS,  // luồng phụ 5.2
        LOCKED_OUT,           // nhập sai quá nhiều lần
        ACCOUNT_DISABLED,     // TrangThai != 1
        SYSTEM_ERROR
    }

    public static AuthResult success(SessionUser user) {
        return new AuthResult(Status.SUCCESS, user, 0);
    }

    public static AuthResult of(Status status) {
        return new AuthResult(status, null, 0);
    }

    public static AuthResult lockedOut(long retryAfterSeconds) {
        return new AuthResult(Status.LOCKED_OUT, null, retryAfterSeconds);
    }

    public boolean isSuccess() {
        return status == Status.SUCCESS;
    }
}
