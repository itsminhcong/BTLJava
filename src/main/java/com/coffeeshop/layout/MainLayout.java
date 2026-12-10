package com.coffeeshop.layout;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.AppLayout.Section;

public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);

        Sidebar sidebar = new Sidebar();
        addToDrawer(sidebar);

        setDrawerOpened(true);

        getStyle()
                .set("--lumo-primary-color", "#795548")
                .set("--lumo-primary-color-50pct", "rgba(121, 85, 72, 0.5)")
                .set("--lumo-primary-color-10pct", "rgba(121, 85, 72, 0.1)")
                .set("--lumo-primary-text-color", "#795548");
    }
}