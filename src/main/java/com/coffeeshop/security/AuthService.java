package com.coffeeshop.security;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinSession;

/** Quản lý trạng thái đăng nhập trong VaadinSession. */
public final class AuthService {
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;

    private AuthService() {
    }

    /** Người dùng đang đăng nhập, hoặc null nếu chưa đăng nhập. */
    public static SessionUser currentUser() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? null : session.getAttribute(SessionUser.class);
    }

    public static boolean isLoggedIn() {
        return currentUser() != null;
    }

    /** Gọi sau khi xác thực thành công. */
    public static void login(SessionUser user) {
        rotateSessionId();
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(SessionUser.class, user);
        session.getSession().setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
    }

    /** Hủy session rồi quay về trang đăng nhập. */
    public static void logout() {
        UI ui = UI.getCurrent();
        VaadinSession session = VaadinSession.getCurrent();
        if (ui != null) {
            ui.getPage().setLocation("/");
        }
        if (session != null) {
            session.getSession().invalidate();
            session.close();
        }
    }

    /** Đổi session id sau khi đăng nhập để chống session fixation. */
    private static void rotateSessionId() {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (request instanceof VaadinServletRequest servletRequest
                && servletRequest.getHttpServletRequest().getSession(false) != null) {
            servletRequest.getHttpServletRequest().changeSessionId();
        }
    }
}
