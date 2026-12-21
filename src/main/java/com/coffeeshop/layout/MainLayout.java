
package com.coffeeshop.layout;

import com.coffeeshop.security.AuthService;
import com.coffeeshop.security.SessionUser;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.AppLayout.Section;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;

public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);

        Sidebar sidebar = new Sidebar();
        addToDrawer(sidebar);
        addToNavbar(createTopBar());

        setDrawerOpened(true);

        getStyle()
                .set("--lumo-primary-color", "#795548")
                .set("--lumo-primary-color-50pct", "rgba(121, 85, 72, 0.5)")
                .set("--lumo-primary-color-10pct", "rgba(121, 85, 72, 0.1)")
                .set("--lumo-primary-text-color", "#795548");
    }

    private HorizontalLayout createTopBar() {
        SessionUser user = AuthService.currentUser();
        String greeting = (user != null && !user.tenHienThi().isBlank())
                ? "Xin chào, " + user.tenHienThi() + "!"
                : "Xin chào!";
        Span username = new Span(greeting);

        Button logout = new Button("Đăng xuất", event -> AuthService.logout());

        HorizontalLayout topBar = new HorizontalLayout(username, logout);
        topBar.setWidthFull();
        topBar.setAlignItems(Alignment.CENTER);
        topBar.expand(username);
        topBar.getStyle().set("padding", "0.5rem 1.5rem");

        return topBar;
    }
}
