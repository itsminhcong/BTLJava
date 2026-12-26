package com.coffeeshop.security;

import java.util.Set;

/**
 * Phân quyền theo vai trò. Quản lý được vào mọi trang; Nhân viên không vào các trang quản trị.
 * Muốn đổi quyền chỉ cần sửa MANAGER_ONLY_ROUTES.
 */
public final class AccessPolicy {
    /** Các route (đoạn đầu của URL) chỉ dành cho Quản lý. */
    private static final Set<String> MANAGER_ONLY_ROUTES =
            Set.of("employees", "ingredients", "thong-ke");

    private AccessPolicy() {
    }

    public static boolean canAccess(SessionUser user, String route) {
        if (user == null) {
            return false;
        }
        if (user.isQuanLy()) {
            return true;
        }
        return !MANAGER_ONLY_ROUTES.contains(route);
    }
}
