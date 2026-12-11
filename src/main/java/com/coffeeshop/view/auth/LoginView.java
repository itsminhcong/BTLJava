//package com.coffeeshop.view.auth;
//
//import com.coffeeshop.config.DatabaseInitializer;
//import com.coffeeshop.service.TaiKhoanService;
//import com.vaadin.flow.component.button.Button;
//import com.vaadin.flow.component.html.H2;
//import com.vaadin.flow.component.html.Paragraph;
//import com.vaadin.flow.component.html.Span;
//import com.vaadin.flow.component.notification.Notification;
//import com.vaadin.flow.component.orderedlayout.VerticalLayout;
//import com.vaadin.flow.component.textfield.PasswordField;
//import com.vaadin.flow.component.textfield.TextField;
//import com.vaadin.flow.router.BeforeEnterEvent;
//import com.vaadin.flow.router.BeforeEnterObserver;
//import com.vaadin.flow.router.PageTitle;
//import com.vaadin.flow.router.Route;
//import com.vaadin.flow.server.VaadinSession;
//
//import java.io.IOException;
//import java.security.GeneralSecurityException;
//import java.sql.SQLException;
//
//@Route("")
//@PageTitle("Đăng nhập | Coffee Shop")
//public class LoginView extends VerticalLayout implements BeforeEnterObserver {
//    private static final System.Logger LOGGER =
//            System.getLogger(LoginView.class.getName());
//
//    public LoginView() {
//        setSizeFull();
//        setAlignItems(Alignment.CENTER);
//        setJustifyContentMode(JustifyContentMode.CENTER);
//        getStyle().set("background", "var(--coffee-background)");
//
//        try {
//            DatabaseInitializer.initialize();
//        } catch (IOException | SQLException | GeneralSecurityException
//                 | IllegalStateException exception) {
//            LOGGER.log(System.Logger.Level.ERROR, "Database initialization failed", exception);
//            add(new H2("Không thể khởi tạo cơ sở dữ liệu"));
//            add(new Paragraph(exception.getMessage()));
//            return;
//        }
//
//        H2 title = new H2("Coffee Shop");
//        title.getStyle().set("color", "#6F4E37").set("margin-bottom", "0");
//        Span subtitle = new Span("Đăng nhập hệ thống quản lý");
//
//        TextField username = new TextField("Tên đăng nhập");
//        username.setWidthFull();
//        username.setRequiredIndicatorVisible(true);
//
//        PasswordField password = new PasswordField("Mật khẩu");
//        password.setWidthFull();
//        password.setRequiredIndicatorVisible(true);
//
//        Button login = new Button("Đăng nhập", event -> authenticate(username, password));
//        login.setWidthFull();
//
//        VerticalLayout form = new VerticalLayout(title, subtitle, username, password, login);
//        form.setWidth("min(100%, 380px)");
//        form.setPadding(true);
//        form.setSpacing(true);
//        form.getStyle()
//                .set("background", "white")
//                .set("border-radius", "12px")
//                .set("box-shadow", "0 8px 28px rgba(62, 48, 40, 0.12)")
//                .set("padding", "2rem");
//        add(form);
//    }
//
//    @Override
//    public void beforeEnter(BeforeEnterEvent event) {
//        if (VaadinSession.getCurrent().getAttribute("username") != null) {
//            event.rerouteTo(com.coffeeshop.view.dashboard.DashboardView.class);
//        }
//    }
//
//    private void authenticate(TextField username, PasswordField password) {
//        String enteredUsername = username.getValue().trim();
//        if (enteredUsername.isEmpty() || password.getValue().isBlank()) {
//            Notification.show("Vui lòng nhập tên đăng nhập và mật khẩu.");
//            return;
//        }
//
//        try {
//            if (new TaiKhoanService().authenticate(enteredUsername, password.getValue())) {
//                VaadinSession.getCurrent().setAttribute("username", enteredUsername);
//                getUI().ifPresent(ui -> ui.navigate(
//                        com.coffeeshop.view.dashboard.DashboardView.class));
//            } else {
//                Notification.show("Tên đăng nhập hoặc mật khẩu không đúng.");
//            }
//        } catch (SQLException | GeneralSecurityException exception) {
//            LOGGER.log(System.Logger.Level.ERROR, "Login failed because of a system error",
//                    exception);
//            Notification.show("Không thể đăng nhập: " + exception.getMessage());
//        }
//    }
//}


package com.coffeeshop.view.auth;

import com.coffeeshop.view.dashboard.DashboardView;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Đăng nhập | Coffee Shop")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background", "var(--coffee-background)");

        H2 title = new H2("Coffee Shop");
        title.getStyle()
                .set("color", "#6F4E37")
                .set("margin-bottom", "0");

        Span subtitle = new Span("Đăng nhập hệ thống quản lý");

        TextField username = new TextField("Tên đăng nhập");
        username.setWidthFull();
        username.setRequiredIndicatorVisible(true);

        PasswordField password = new PasswordField("Mật khẩu");
        password.setWidthFull();
        password.setRequiredIndicatorVisible(true);

        Button login = new Button("Đăng nhập", event -> {
            getUI().ifPresent(ui -> ui.navigate(DashboardView.class));
        });

        login.setWidthFull();

        VerticalLayout form = new VerticalLayout(
                title, subtitle, username, password, login
        );

        form.setWidth("min(100%, 380px)");
        form.setPadding(true);
        form.setSpacing(true);

        form.getStyle()
                .set("background", "white")
                .set("border-radius", "12px")
                .set("box-shadow", "0 8px 28px rgba(62, 48, 40, 0.12)")
                .set("padding", "2rem");

        add(form);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        // Tạm thời không kiểm tra đăng nhập
    }
}
