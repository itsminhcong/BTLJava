package com.coffeeshop.view.ingredient;

import com.coffeeshop.layout.MainLayout;
import com.coffeeshop.model.DanhMuc;
import com.coffeeshop.model.Kho;
import com.coffeeshop.model.SanPham;
import com.coffeeshop.service.DanhMucService;
import com.coffeeshop.service.KhoService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "ingredients", layout = MainLayout.class)
@PageTitle("Quản lý nguyên liệu | Quán cà phê")
public class IngredientView extends VerticalLayout {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 20;

    private final KhoService khoService = new KhoService();
    private final DanhMucService danhMucService = new DanhMucService();

    private final Grid<Kho> grid = new Grid<>(Kho.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final IntegerField thresholdField = new IntegerField("Ngưỡng sắp hết");
    private final Checkbox lowStockOnly = new Checkbox("Chỉ hiện sắp hết");

    private final Span totalItemsValue = new Span("0");
    private final Span totalStockValue = new Span("0");
    private final Span lowStockValue = new Span("0");
    private final Span discontinuedValue = new Span("0");

    private List<Kho> allStockItems = new ArrayList<>();
    private List<DanhMuc> allCategories = new ArrayList<>();

    public IngredientView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "var(--coffee-background)");

        add(createHeader(), createSummaryCards(), createToolbar(), createGrid());
        loadData();
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2("Quản lý nguyên liệu & kho");
        title.getStyle()
                .set("margin", "0")
                .set("color", "#5D4037")
                .set("font-weight", "800");

        Span subtitle = new Span("Theo dõi tồn kho, nhập kho, điều chỉnh số lượng và quản lý danh mục sản phẩm");
        subtitle.getStyle()
                .set("color", "#7E6B5E")
                .set("font-size", "14px");

        VerticalLayout titleBox = new VerticalLayout(title, subtitle);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Button refreshButton = new Button("Làm mới", new Icon(VaadinIcon.REFRESH), e -> loadData());
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button categoryButton = new Button("Quản lý danh mục", new Icon(VaadinIcon.TAGS), e -> openCategoryDialog());

        Button addButton = new Button("Thêm sản phẩm", new Icon(VaadinIcon.PLUS), e -> openCreateProductDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout actions = new HorizontalLayout(refreshButton, categoryButton, addButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(titleBox, actions);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createSummaryCards() {
        HorizontalLayout cards = new HorizontalLayout(
                createStatCard("Tổng mặt hàng", totalItemsValue, "#6F4E37"),
                createStatCard("Tổng số lượng tồn", totalStockValue, "#1565C0"),
                createStatCard("Sắp hết / hết hàng", lowStockValue, "#EF6C00"),
                createStatCard("Ngừng kinh doanh", discontinuedValue, "#C62828")
        );
        cards.setWidthFull();
        cards.setSpacing(true);
        return cards;
    }

    private Div createStatCard(String label, Span valueSpan, String accentColor) {
        Span labelSpan = new Span(label);
        labelSpan.getStyle()
                .set("font-size", "13px")
                .set("color", "#7E6B5E")
                .set("font-weight", "600");

        valueSpan.getStyle()
                .set("font-size", "24px")
                .set("font-weight", "800")
                .set("color", accentColor);

        VerticalLayout inner = new VerticalLayout(labelSpan, valueSpan);
        inner.setPadding(false);
        inner.setSpacing(false);

        Div card = new Div(inner);
        card.setWidthFull();
        card.getStyle()
                .set("background", "#FFFFFF")
                .set("border", "1px solid #E8DED2")
                .set("border-left", "4px solid " + accentColor)
                .set("border-radius", "10px")
                .set("padding", "14px 18px")
                .set("box-sizing", "border-box");
        return card;
    }

    private HorizontalLayout createToolbar() {
        searchField.setPlaceholder("Tìm theo tên sản phẩm, mã kho...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> applyFilter());
        searchField.setWidth("280px");

        categoryFilter.setLabel("Danh mục");
        categoryFilter.setItems("Tất cả");
        categoryFilter.setValue("Tất cả");
        categoryFilter.addValueChangeListener(e -> applyFilter());
        categoryFilter.setWidth("180px");

        statusFilter.setLabel("Trạng thái");
        statusFilter.setItems("Tất cả", "Đang bán", "Ngừng kinh doanh");
        statusFilter.setValue("Tất cả");
        statusFilter.addValueChangeListener(e -> applyFilter());
        statusFilter.setWidth("180px");

        thresholdField.setMin(0);
        thresholdField.setValue(DEFAULT_LOW_STOCK_THRESHOLD);
        thresholdField.setStepButtonsVisible(true);
        thresholdField.setWidth("140px");
        thresholdField.addValueChangeListener(e -> {
            updateSummaryCards();
            applyFilter();
        });

        lowStockOnly.addValueChangeListener(e -> applyFilter());

        HorizontalLayout toolbar = new HorizontalLayout(
                searchField, categoryFilter, statusFilter, thresholdField, lowStockOnly
        );
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.getStyle()
                .set("background", "#FFFFFF")
                .set("border", "1px solid #E8DED2")
                .set("border-radius", "10px")
                .set("padding", "12px 16px")
                .set("box-sizing", "border-box");
        return toolbar;
    }

    private Div createGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setSizeFull();

        grid.addColumn(Kho::getMaKho)
                .setHeader("Mã kho")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(Kho::getTenSanPham)
                .setHeader("Sản phẩm / Nguyên liệu")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(kho -> kho.getTenDanhMuc() == null ? "-" : kho.getTenDanhMuc())
                .setHeader("Danh mục")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(kho -> formatMoney(kho.getDonGia()))
                .setHeader("Đơn giá")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addComponentColumn(this::createStockBadge)
                .setHeader("Tồn kho")
                .setSortable(true)
                .setComparator(Kho::getSoLuongTon)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(kho -> kho.getNgayCapNhat() == null ? "-" : kho.getNgayCapNhat().format(DATE_FORMATTER))
                .setHeader("Ngày cập nhật")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addComponentColumn(this::createStatusBadge)
                .setHeader("Trạng thái")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addComponentColumn(this::createActionButtons)
                .setHeader("Thao tác")
                .setAutoWidth(true)
                .setFlexGrow(0);

        Div wrapper = new Div(grid);
        wrapper.setSizeFull();
        wrapper.getStyle()
                .set("background", "#FFFFFF")
                .set("border", "1px solid #E8DED2")
                .set("border-radius", "10px")
                .set("overflow", "hidden");
        return wrapper;
    }

    private Span createStockBadge(Kho kho) {
        int qty = kho.getSoLuongTon();
        int threshold = getThreshold();
        String bg;
        String color;
        String label = String.valueOf(qty);

        if (qty <= 0) {
            bg = "#FFEBEE";
            color = "#C62828";
            label = "0 (Hết hàng)";
        } else if (qty <= threshold) {
            bg = "#FFF3E0";
            color = "#EF6C00";
            label = qty + " (Sắp hết)";
        } else {
            bg = "#E8F5E9";
            color = "#2E7D32";
        }

        Span badge = new Span(label);
        badge.getStyle()
                .set("padding", "4px 10px")
                .set("border-radius", "999px")
                .set("font-size", "12px")
                .set("font-weight", "600")
                .set("background-color", bg)
                .set("color", color);
        return badge;
    }

    private Span createStatusBadge(Kho kho) {
        boolean isActive = "Đang bán".equals(kho.getTrangThaiSanPham());
        Span badge = new Span(kho.getTrangThaiSanPham() == null ? "-" : kho.getTrangThaiSanPham());
        badge.getStyle()
                .set("padding", "4px 10px")
                .set("border-radius", "999px")
                .set("font-size", "12px")
                .set("font-weight", "600")
                .set("background-color", isActive ? "#E3F2FD" : "#FFEBEE")
                .set("color", isActive ? "#1565C0" : "#C62828");
        return badge;
    }

    private HorizontalLayout createActionButtons(Kho kho) {
        Button importBtn = new Button(new Icon(VaadinIcon.PLUS_CIRCLE), e -> openImportDialog(kho));
        importBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);
        importBtn.setTooltipText("Nhập kho");

        Button adjustBtn = new Button(new Icon(VaadinIcon.SLIDERS), e -> openAdjustDialog(kho));
        adjustBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        adjustBtn.setTooltipText("Điều chỉnh tồn kho");

        Button editBtn = new Button(new Icon(VaadinIcon.EDIT), e -> openEditProductDialog(kho));
        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        editBtn.setTooltipText("Sửa thông tin sản phẩm");

        boolean isActive = "Đang bán".equals(kho.getTrangThaiSanPham());
        Button toggleStatusBtn = new Button(
                new Icon(isActive ? VaadinIcon.BAN : VaadinIcon.CHECK_CIRCLE),
                e -> openToggleStatusDialog(kho)
        );
        toggleStatusBtn.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_SMALL,
                isActive ? ButtonVariant.LUMO_ERROR : ButtonVariant.LUMO_SUCCESS
        );
        toggleStatusBtn.setTooltipText(isActive ? "Ngừng kinh doanh" : "Mở bán lại");

        HorizontalLayout actions = new HorizontalLayout(importBtn, adjustBtn, editBtn, toggleStatusBtn);
        actions.setSpacing(false);
        return actions;
    }

    private void loadData() {
        try {
            allCategories = danhMucService.findAll();
            List<String> categoryNames = new ArrayList<>();
            categoryNames.add("Tất cả");
            for (DanhMuc dm : allCategories) {
                categoryNames.add(dm.getTenDanhMuc());
            }
            String previousCat = categoryFilter.getValue();
            categoryFilter.setItems(categoryNames);
            categoryFilter.setValue(categoryNames.contains(previousCat) ? previousCat : "Tất cả");

            allStockItems = khoService.findAll();
            updateSummaryCards();
            applyFilter();
        } catch (SQLException exception) {
            showError("Không thể tải dữ liệu kho nguyên liệu: " + exception.getMessage());
        }
    }

    private void updateSummaryCards() {
        int threshold = getThreshold();
        long totalItems = allStockItems.size();
        long totalStock = allStockItems.stream().mapToLong(Kho::getSoLuongTon).sum();
        long lowStockCount = allStockItems.stream()
                .filter(k -> k.getSoLuongTon() <= threshold && "Đang bán".equals(k.getTrangThaiSanPham()))
                .count();
        long discontinued = allStockItems.stream()
                .filter(k -> "Ngừng kinh doanh".equals(k.getTrangThaiSanPham()))
                .count();

        totalItemsValue.setText(String.valueOf(totalItems));
        totalStockValue.setText(String.format("%,d", totalStock));
        lowStockValue.setText(String.valueOf(lowStockCount));
        discontinuedValue.setText(String.valueOf(discontinued));
    }

    private void applyFilter() {
        String keyword = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase();
        String category = categoryFilter.getValue();
        String status = statusFilter.getValue();
        int threshold = getThreshold();
        boolean onlyLow = Boolean.TRUE.equals(lowStockOnly.getValue());

        List<Kho> filtered = allStockItems.stream().filter(k -> {
            boolean matchCategory = category == null || "Tất cả".equals(category)
                    || category.equals(k.getTenDanhMuc());
            boolean matchStatus = status == null || "Tất cả".equals(status)
                    || status.equals(k.getTrangThaiSanPham());
            boolean matchLow = !onlyLow || k.getSoLuongTon() <= threshold;
            boolean matchKeyword = keyword.isEmpty()
                    || containsIgnoreCase(k.getTenSanPham(), keyword)
                    || containsIgnoreCase(k.getMaKho(), keyword)
                    || String.valueOf(k.getMaSanPham()).contains(keyword);
            return matchCategory && matchStatus && matchLow && matchKeyword;
        }).collect(Collectors.toList());

        grid.setItems(filtered);
    }

    private void openImportDialog(Kho kho) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Nhập kho: " + kho.getTenSanPham());
        dialog.setWidth("420px");

        TextField maKho = new TextField("Mã kho");
        maKho.setValue(kho.getMaKho());
        maKho.setReadOnly(true);
        maKho.setWidthFull();

        TextField currentStock = new TextField("Số lượng tồn hiện tại");
        currentStock.setValue(String.valueOf(kho.getSoLuongTon()));
        currentStock.setReadOnly(true);
        currentStock.setWidthFull();

        IntegerField addQuantity = new IntegerField("Số lượng nhập thêm");
        addQuantity.setMin(1);
        addQuantity.setValue(10);
        addQuantity.setStepButtonsVisible(true);
        addQuantity.setRequiredIndicatorVisible(true);
        addQuantity.setWidthFull();

        VerticalLayout content = new VerticalLayout(maKho, currentStock, addQuantity);
        content.setPadding(false);
        dialog.add(content);

        Button saveBtn = new Button("Lưu nhập kho", e -> {
            try {
                khoService.importStock(kho.getMaKho(), addQuantity.getValue());
                dialog.close();
                loadData();
                showSuccess("Nhập kho thành công.");
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openAdjustDialog(Kho kho) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Điều chỉnh tồn kho: " + kho.getTenSanPham());
        dialog.setWidth("420px");

        TextField maKho = new TextField("Mã kho");
        maKho.setValue(kho.getMaKho());
        maKho.setReadOnly(true);
        maKho.setWidthFull();

        TextField currentStock = new TextField("Số lượng tồn hiện tại");
        currentStock.setValue(String.valueOf(kho.getSoLuongTon()));
        currentStock.setReadOnly(true);
        currentStock.setWidthFull();

        IntegerField newQuantity = new IntegerField("Số lượng tồn mới");
        newQuantity.setMin(0);
        newQuantity.setValue(kho.getSoLuongTon());
        newQuantity.setStepButtonsVisible(true);
        newQuantity.setRequiredIndicatorVisible(true);
        newQuantity.setHelperText("Số lượng tồn sau điều chỉnh không được nhỏ hơn 0");
        newQuantity.setWidthFull();

        VerticalLayout content = new VerticalLayout(maKho, currentStock, newQuantity);
        content.setPadding(false);
        dialog.add(content);

        Button saveBtn = new Button("Lưu điều chỉnh", e -> {
            try {
                khoService.adjustStock(kho.getMaKho(), newQuantity.getValue());
                dialog.close();
                loadData();
                showSuccess("Đã điều chỉnh số lượng tồn kho.");
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openCreateProductDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Thêm sản phẩm & khởi tạo tồn kho");
        dialog.setWidth("540px");

        TextField tenSP = new TextField("Tên sản phẩm / nguyên liệu");
        tenSP.setRequiredIndicatorVisible(true);

        ComboBox<DanhMuc> danhMucCombo = new ComboBox<>("Danh mục");
        danhMucCombo.setItems(allCategories);
        danhMucCombo.setItemLabelGenerator(DanhMuc::getTenDanhMuc);
        danhMucCombo.setRequiredIndicatorVisible(true);
        if (!allCategories.isEmpty()) {
            danhMucCombo.setValue(allCategories.get(0));
        }

        BigDecimalField donGia = new BigDecimalField("Đơn giá (VNĐ)");
        donGia.setValue(BigDecimal.valueOf(30000));
        donGia.setRequiredIndicatorVisible(true);

        IntegerField initialStock = new IntegerField("Số lượng tồn ban đầu");
        initialStock.setMin(0);
        initialStock.setValue(50);
        initialStock.setStepButtonsVisible(true);
        initialStock.setRequiredIndicatorVisible(true);

        TextArea moTa = new TextArea("Mô tả");
        moTa.setWidthFull();

        FormLayout form = new FormLayout(tenSP, danhMucCombo, donGia, initialStock, moTa);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("420px", 2)
        );
        form.setColspan(moTa, 2);
        dialog.add(form);

        Button saveBtn = new Button("Lưu", e -> {
            SanPham sp = new SanPham();
            sp.setTenSanPham(tenSP.getValue());
            sp.setMaDanhMuc(danhMucCombo.getValue() == null ? null : danhMucCombo.getValue().getMaDanhMuc());
            sp.setDonGia(donGia.getValue());
            sp.setMoTa(moTa.getValue());
            try {
                khoService.createProductWithInitialStock(sp, initialStock.getValue());
                dialog.close();
                loadData();
                showSuccess("Thêm sản phẩm và tạo bản ghi kho thành công.");
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openEditProductDialog(Kho kho) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Cập nhật sản phẩm #" + kho.getMaSanPham());
        dialog.setWidth("540px");

        TextField tenSP = new TextField("Tên sản phẩm / nguyên liệu");
        tenSP.setValue(kho.getTenSanPham() == null ? "" : kho.getTenSanPham());
        tenSP.setRequiredIndicatorVisible(true);

        ComboBox<DanhMuc> danhMucCombo = new ComboBox<>("Danh mục");
        danhMucCombo.setItems(allCategories);
        danhMucCombo.setItemLabelGenerator(DanhMuc::getTenDanhMuc);
        allCategories.stream()
                .filter(dm -> dm.getMaDanhMuc().equals(kho.getMaDanhMuc()))
                .findFirst()
                .ifPresent(danhMucCombo::setValue);
        danhMucCombo.setRequiredIndicatorVisible(true);

        BigDecimalField donGia = new BigDecimalField("Đơn giá (VNĐ)");
        donGia.setValue(kho.getDonGia());
        donGia.setRequiredIndicatorVisible(true);

        ComboBox<String> trangThai = new ComboBox<>("Trạng thái");
        trangThai.setItems("Đang bán", "Ngừng kinh doanh");
        trangThai.setValue(kho.getTrangThaiSanPham());

        TextArea moTa = new TextArea("Mô tả");
        moTa.setValue(kho.getMoTaSanPham() == null ? "" : kho.getMoTaSanPham());
        moTa.setWidthFull();

        FormLayout form = new FormLayout(tenSP, danhMucCombo, donGia, trangThai, moTa);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("420px", 2)
        );
        form.setColspan(moTa, 2);
        dialog.add(form);

        Button saveBtn = new Button("Cập nhật", e -> {
            SanPham sp = new SanPham();
            sp.setMaSanPham(kho.getMaSanPham());
            sp.setTenSanPham(tenSP.getValue());
            sp.setMaDanhMuc(danhMucCombo.getValue() == null ? null : danhMucCombo.getValue().getMaDanhMuc());
            sp.setDonGia(donGia.getValue());
            sp.setTrangThai(trangThai.getValue());
            sp.setMoTa(moTa.getValue());
            try {
                khoService.updateProductInfo(sp);
                dialog.close();
                loadData();
                showSuccess("Cập nhật thông tin sản phẩm thành công.");
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openToggleStatusDialog(Kho kho) {
        boolean isActive = "Đang bán".equals(kho.getTrangThaiSanPham());
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isActive ? "Ngừng kinh doanh sản phẩm" : "Mở bán lại sản phẩm");
        dialog.setWidth("440px");

        String extraNote = "";
        if (isActive) {
            try {
                if (khoService.isProductUsedInOrders(kho.getMaSanPham())) {
                    extraNote = " Sản phẩm này đã phát sinh trong đơn hàng nên hệ thống sẽ chuyển sang ngừng kinh doanh thay vì xóa.";
                }
            } catch (SQLException ignored) {
            }
        }

        Span text = new Span(
                (isActive ? "Bạn có chắc muốn ngừng kinh doanh \"" : "Bạn có chắc muốn mở bán lại \"")
                        + kho.getTenSanPham() + "\"?" + extraNote
        );
        dialog.add(text);

        Button confirmBtn = new Button("Xác nhận", e -> {
            try {
                if (isActive) {
                    khoService.discontinueProduct(kho.getMaSanPham());
                    showSuccess("Đã chuyển sản phẩm sang trạng thái Ngừng kinh doanh.");
                } else {
                    khoService.reactivateProduct(kho.getMaSanPham());
                    showSuccess("Đã mở bán lại sản phẩm.");
                }
                dialog.close();
                loadData();
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        confirmBtn.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                isActive ? ButtonVariant.LUMO_ERROR : ButtonVariant.LUMO_SUCCESS
        );

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), confirmBtn);
        dialog.open();
    }

    private void openCategoryDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Quản lý danh mục sản phẩm");
        dialog.setWidth("680px");

        Grid<DanhMuc> catGrid = new Grid<>(DanhMuc.class, false);
        catGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        catGrid.setHeight("260px");
        catGrid.addColumn(DanhMuc::getMaDanhMuc).setHeader("Mã").setAutoWidth(true).setFlexGrow(0);
        catGrid.addColumn(DanhMuc::getTenDanhMuc).setHeader("Tên danh mục").setAutoWidth(true).setFlexGrow(1);
        catGrid.addColumn(dm -> dm.getMoTa() == null ? "-" : dm.getMoTa()).setHeader("Mô tả").setFlexGrow(1);

        TextField maDM = new TextField("Mã danh mục");
        TextField tenDM = new TextField("Tên danh mục");
        TextField moTaDM = new TextField("Mô tả");
        moTaDM.setWidthFull();

        final boolean[] isEditMode = {false};

        Runnable resetForm = () -> {
            isEditMode[0] = false;
            maDM.setReadOnly(false);
            try {
                maDM.setValue(danhMucService.generateNextId());
            } catch (SQLException ignored) {
                maDM.clear();
            }
            tenDM.clear();
            moTaDM.clear();
        };
        resetForm.run();

        catGrid.setItems(allCategories);
        catGrid.addItemClickListener(event -> {
            DanhMuc selected = event.getItem();
            isEditMode[0] = true;
            maDM.setValue(selected.getMaDanhMuc());
            maDM.setReadOnly(true);
            tenDM.setValue(selected.getTenDanhMuc() == null ? "" : selected.getTenDanhMuc());
            moTaDM.setValue(selected.getMoTa() == null ? "" : selected.getMoTa());
        });

        FormLayout form = new FormLayout(maDM, tenDM, moTaDM);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("420px", 2)
        );
        form.setColspan(moTaDM, 2);

        Button newBtn = new Button("Tạo mới", e -> resetForm.run());
        Button saveCatBtn = new Button("Lưu danh mục", e -> {
            DanhMuc dm = new DanhMuc(maDM.getValue(), tenDM.getValue(), moTaDM.getValue());
            try {
                if (isEditMode[0]) {
                    danhMucService.update(dm);
                    showSuccess("Đã cập nhật danh mục.");
                } else {
                    danhMucService.create(dm);
                    showSuccess("Đã thêm danh mục mới.");
                }
                loadData();
                catGrid.setItems(allCategories);
                resetForm.run();
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveCatBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout formActions = new HorizontalLayout(newBtn, saveCatBtn);
        VerticalLayout content = new VerticalLayout(catGrid, form, formActions);
        content.setPadding(false);
        dialog.add(content);
        dialog.getFooter().add(new Button("Đóng", e -> dialog.close()));
        dialog.open();
    }

    private int getThreshold() {
        Integer value = thresholdField.getValue();
        return value == null || value < 0 ? DEFAULT_LOW_STOCK_THRESHOLD : value;
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }
        return String.format("%,.0f đ", amount);
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 4500, Notification.Position.BOTTOM_END);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
