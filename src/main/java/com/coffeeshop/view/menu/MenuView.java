package com.coffeeshop.view.menu;

import com.coffeeshop.layout.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route(value = "menu", layout = MainLayout.class)
@PageTitle("Thực đơn | Coffee Shop")
public class MenuView extends VerticalLayout {
    public MenuView() {
        setPadding(true);
        add(new H1("Thực đơn"), new Paragraph("Quản lý danh mục và sản phẩm của quán."));

    }
}
