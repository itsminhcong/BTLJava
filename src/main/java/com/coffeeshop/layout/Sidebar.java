
package com.coffeeshop.layout;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

public class Sidebar extends VerticalLayout {

    public Sidebar() {
        createLogo();
        createMenu();

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background-color", "#F8F4EE")
                .set("border-right", "1px solid #E8DED2")
                .set("overflow-x", "hidden")
                .set("overflow-y", "auto")
                .set("box-sizing", "border-box");
    }

    private void createLogo() {
        VerticalLayout logo = new VerticalLayout();

        H2 title = new H2("QUÁN CÀ PHÊ");
        Span subtitle = new Span("HỆ THỐNG QUẢN LÝ");

        title.getStyle()
                .set("color", "#6F4E37")
                .set("font-size", "22px")
                .set("font-weight", "800")
                .set("margin", "0")
                .set("white-space", "nowrap");

        subtitle.getStyle()
                .set("color", "#A1887F")
                .set("font-size", "10px")
                .set("letter-spacing", "2px")
                .set("font-weight", "600")
                .set("white-space", "nowrap");

        logo.add(title, subtitle);

        logo.setPadding(false);
        logo.setSpacing(false);

        logo.getStyle()
                .set("padding", "30px 20px")
                .set("border-bottom", "1px solid #E8DED2")
                .set("box-sizing", "border-box")
                .set("width", "100%")
                .set("overflow", "hidden");

        add(logo);
    }

    private void createMenu() {
        SideNav sideNav = new SideNav();

        sideNav.addItem(
                new SideNavItem("Trang chủ", "dashboard")
        );

        sideNav.addItem(
                new SideNavItem("Nhân viên", "employees")
        );

        sideNav.addItem(
                new SideNavItem("Thực đơn", "menu")
        );

        sideNav.addItem(
                new SideNavItem("Bàn", "tables")
        );

        sideNav.addItem(
                new SideNavItem("Quản lý đơn hàng", "don-hang")
        );

        sideNav.addItem(
                new SideNavItem("Nguyên liệu", "ingredients")
        );

        sideNav.addItem(
                new SideNavItem("Thống kê doanh thu", "thong-ke")
        );

        sideNav.setWidthFull();

        sideNav.getStyle()
                .set("padding", "16px 12px")
                .set("box-sizing", "border-box")
                .set("overflow-x", "hidden");

        add(sideNav);
    }
}
