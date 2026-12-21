package com.coffeeshop.view.auth;

import com.coffeeshop.security.AuthResult;
import com.coffeeshop.security.AuthService;
import com.coffeeshop.service.TaiKhoanService;
import com.coffeeshop.view.dashboard.DashboardView;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Đăng nhập | Coffee Shop")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    private final TextField username = new TextField("Tên đăng nhập");
    private final PasswordField password = new PasswordField("Mật khẩu");
    private final Span errorMessage = new Span();
    private final Button login = new Button("Đăng nhập");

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

        username.setWidthFull();
        username.setRequiredIndicatorVisible(true);
        username.setMaxLength(50);
        username.setAutocomplete(Autocomplete.USERNAME);
        username.setAutofocus(true);

        password.setWidthFull();
        password.setRequiredIndicatorVisible(true);
        password.setMaxLength(128);
        password.setAutocomplete(Autocomplete.CURRENT_PASSWORD);

        errorMessage.setVisible(false);
        errorMessage.getElement().setAttribute("role", "alert");
        errorMessage.getStyle()
                .set("color", "#B3261E")
                .set("font-size", "var(--lumo-font-size-s)");

        login.setWidthFull();
        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        login.addClickShortcut(Key.ENTER);
        login.addClickListener(event -> authenticate());

        VerticalLayout form = new VerticalLayout(
                title, subtitle, username, password, errorMessage, login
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
        // Đã đăng nhập thì không cần quay lại trang đăng nhập
        if (AuthService.isLoggedIn()) {
            event.rerouteTo(DashboardView.class);
        }
    }

    private void authenticate() {
        errorMessage.setVisible(false);
        login.setEnabled(false);
        try {
            AuthResult result = taiKhoanService.authenticate(username.getValue(), password.getValue());

            if (result.isSuccess()) {
                AuthService.login(result.user());
                password.clear();
                getUI().ifPresent(ui -> ui.navigate(DashboardView.class));
                return;
            }

            showError(messageFor(result));
            password.clear();
            (result.status() == AuthResult.Status.EMPTY_INPUT && username.getValue().isBlank()
                    ? username : password).focus();
        } finally {
            login.setEnabled(true);
        }
    }

    private String messageFor(AuthResult result) {
        return switch (result.status()) {
            case EMPTY_INPUT -> "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.";
            case INVALID_CREDENTIALS -> "Tên đăng nhập hoặc mật khẩu không chính xác.";
            case LOCKED_OUT -> "Bạn đã nhập sai quá nhiều lần. Vui lòng thử lại sau "
                    + Math.max(1, (result.retryAfterSeconds() + 59) / 60) + " phút.";
            case ACCOUNT_DISABLED -> "Tài khoản đã bị khóa. Vui lòng liên hệ quản lý.";
            case SYSTEM_ERROR -> "Không thể đăng nhập lúc này. Vui lòng thử lại sau.";
            case SUCCESS -> "";
        };
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }
}
