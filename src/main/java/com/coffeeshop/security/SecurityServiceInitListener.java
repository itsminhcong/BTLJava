package com.coffeeshop.security;

import com.coffeeshop.view.auth.LoginView;
import com.coffeeshop.view.dashboard.DashboardView;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;

/**
 * Chạy trước MỌI lần điều hướng: chưa đăng nhập thì chuyển về trang đăng nhập,
 * đăng nhập rồi nhưng không đủ quyền thì đưa về trang chủ.
 * Đăng ký qua META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener.
 */
public class SecurityServiceInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        if (LoginView.class.equals(event.getNavigationTarget())) {
            return;
        }
        SessionUser user = AuthService.currentUser();
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        String route = event.getLocation().getFirstSegment();
        if (!AccessPolicy.canAccess(user, route)) {
            Notification notification = Notification.show(
                    "Bạn không có quyền truy cập chức năng này.",
                    4000,
                    Notification.Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            event.forwardTo(DashboardView.class);
        }
    }
}
