package com.coffeeshop.view.table;

import com.coffeeshop.model.Ban;
import com.coffeeshop.service.BanService;
import com.coffeeshop.layout.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "tables", layout = MainLayout.class)
@PageTitle("Quản lý bàn | Quán cà phê")
public class TableView extends VerticalLayout {
    private final BanService banService = new BanService();
    private final Grid<Ban> grid = new Grid<>(Ban.class, false);
    private final TextField search = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>("Trạng thái");
    private final Span totalCount = new Span("0");
    private final Span availableCount = new Span("0");
    private final Span occupiedCount = new Span("0");
    private List<Ban> allTables = new ArrayList<>();

    public TableView() {
        setSizeFull();
        VerticalLayout content = new VerticalLayout();
        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);
        content.getStyle().set("background-color", "var(--coffee-background)");

        content.add(createHeader(), createSummary(), createToolbar(), createGrid());
        content.expand(grid);
        add(content);
        loadData();
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2("Quản lý bàn");
        title.getStyle().set("margin", "0").set("color", "#5D4037").set("font-weight", "800");
        Span subtitle = new Span("Theo dõi trạng thái, sức chứa và thông tin bàn");
        subtitle.getStyle().set("color", "#7E6B5E").set("font-size", "14px");
        VerticalLayout titleBox = new VerticalLayout(title, subtitle);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Button add = new Button("Thêm bàn", event -> openEditor(null));
        Button refresh = new Button("Làm mới", event -> loadData());
        HorizontalLayout actions = new HorizontalLayout(refresh, add);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(titleBox, actions);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createSummary() {
        HorizontalLayout cards = new HorizontalLayout(
                summaryCard("Tổng số bàn", totalCount, "#6F4E37"),
                summaryCard("Bàn trống", availableCount, "#2E7D32"),
                summaryCard("Đang sử dụng", occupiedCount, "#EF6C00"));
        cards.setWidthFull();
        return cards;
    }

    private Div summaryCard(String label, Span value, String accent) {
        Span caption = new Span(label);
        caption.getStyle().set("font-size", "13px").set("color", "#7E6B5E").set("font-weight", "600");
        value.getStyle().set("font-size", "24px").set("font-weight", "800").set("color", accent);
        VerticalLayout inner = new VerticalLayout(caption, value);
        inner.setPadding(false);
        inner.setSpacing(false);
        Div card = new Div(inner);
        card.setWidthFull();
        card.getStyle().set("background", "#FFFFFF")
                .set("border", "1px solid #E8DED2")
                .set("border-left", "4px solid " + accent)
                .set("border-radius", "10px")
                .set("padding", "14px 18px")
                .set("box-sizing", "border-box");
        return card;
    }

    private HorizontalLayout createToolbar() {
        search.setPlaceholder("Tìm theo mã bàn hoặc tên bàn");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(event -> applyFilter());
        search.setWidth("320px");

        statusFilter.setItems("Tất cả", "Trống", "Đang sử dụng");
        statusFilter.setValue("Tất cả");
        statusFilter.addValueChangeListener(event -> applyFilter());
        statusFilter.setWidth("190px");

        HorizontalLayout toolbar = new HorizontalLayout(search, statusFilter);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.getStyle().set("background", "#FFFFFF")
                .set("border", "1px solid #E8DED2")
                .set("border-radius", "10px")
                .set("padding", "12px 16px")
                .set("box-sizing", "border-box");
        return toolbar;
    }

    private Grid<Ban> createGrid() {
        grid.addColumn(Ban::getMaBan).setHeader("Mã bàn").setAutoWidth(true).setSortable(true);
        grid.addColumn(Ban::getTenBan).setHeader("Tên bàn").setAutoWidth(true).setSortable(true);
        grid.addColumn(Ban::getSucChua).setHeader("Sức chứa").setAutoWidth(true);
        grid.addColumn(Ban::getTrangThai).setHeader("Trạng thái").setAutoWidth(true);
        grid.addComponentColumn(table -> {
            Button edit = new Button("Sửa", event -> openEditor(table));
            Button delete = new Button("Xóa", event -> confirmDelete(table));
            HorizontalLayout actions = new HorizontalLayout(edit, delete);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Thao tác").setAutoWidth(true);
        grid.setSizeFull();
        return grid;
    }

    private void loadData() {
        try {
            allTables = banService.findAll();
            totalCount.setText(String.valueOf(allTables.size()));
            availableCount.setText(String.valueOf(allTables.stream()
                    .filter(table -> "Trống".equals(table.getTrangThai())).count()));
            occupiedCount.setText(String.valueOf(allTables.stream()
                    .filter(table -> "Đang sử dụng".equals(table.getTrangThai())).count()));
            applyFilter();
        } catch (SQLException exception) {
            Notification.show("Không thể tải danh sách bàn: " + exception.getMessage(),
                    4000, Notification.Position.BOTTOM_END);
        }
    }

    private void applyFilter() {
        String keyword = search.getValue() == null
                ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        String status = statusFilter.getValue();
        grid.setItems(allTables.stream()
                .filter(table -> status == null || "Tất cả".equals(status)
                        || status.equals(table.getTrangThai()))
                .filter(table -> keyword.isEmpty()
                        || table.getMaBan().toLowerCase(Locale.ROOT).contains(keyword)
                        || table.getTenBan().toLowerCase(Locale.ROOT).contains(keyword))
                .collect(Collectors.toList()));
    }

    private void openEditor(Ban existing) {
        boolean creating = existing == null;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(creating ? "Thêm bàn mới" : "Cập nhật bàn");
        dialog.setWidth("420px");

        TextField id = new TextField("Mã bàn");
        id.setPlaceholder("Ví dụ: B11");
        id.setMaxLength(50);
        id.setWidthFull();
        if (!creating) {
            id.setValue(existing.getMaBan());
            id.setReadOnly(true);
        }
        TextField name = new TextField("Tên bàn");
        name.setMaxLength(50);
        name.setWidthFull();
        IntegerField capacity = new IntegerField("Sức chứa");
        capacity.setMin(1);
        capacity.setStepButtonsVisible(true);
        capacity.setWidthFull();
        ComboBox<String> status = new ComboBox<>("Trạng thái");
        status.setItems("Trống", "Đang sử dụng");
        status.setWidthFull();
        if (creating) {
            status.setValue("Trống");
            capacity.setValue(2);
        } else {
            name.setValue(existing.getTenBan());
            capacity.setValue(existing.getSucChua());
            status.setValue(existing.getTrangThai());
        }

        Button save = new Button(creating ? "Thêm bàn" : "Lưu thay đổi", event -> {
            Ban table = new Ban();
            table.setMaBan(id.getValue());
            table.setTenBan(name.getValue());
            table.setSucChua(capacity.getValue() == null ? 0 : capacity.getValue());
            table.setTrangThai(status.getValue());
            try {
                if (creating) {
                    banService.create(table);
                } else {
                    banService.update(table);
                }
                dialog.close();
                loadData();
                Notification.show(creating ? "Đã thêm bàn." : "Đã cập nhật bàn.");
            } catch (SQLException | IllegalArgumentException exception) {
                Notification.show("Không thể lưu bàn: " + exception.getMessage(),
                        4000, Notification.Position.BOTTOM_END);
            }
        });
        Button cancel = new Button("Hủy", event -> dialog.close());
        dialog.add(new VerticalLayout(id, name, capacity, status));
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void confirmDelete(Ban table) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Xóa " + table.getTenBan() + "?");
        dialog.add(new Span("Bàn đã có đơn hàng sẽ không thể bị xóa."));
        Button cancel = new Button("Hủy", event -> dialog.close());
        Button confirm = new Button("Xóa", event -> {
            try {
                banService.delete(table.getMaBan());
                dialog.close();
                loadData();
                Notification.show("Đã xóa bàn.");
            } catch (SQLException | IllegalArgumentException exception) {
                Notification.show("Không thể xóa bàn: " + exception.getMessage(),
                        4000, Notification.Position.BOTTOM_END);
            }
        });
        dialog.getFooter().add(cancel, confirm);
        dialog.open();
    }
}
