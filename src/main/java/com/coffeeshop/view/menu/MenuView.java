
package com.coffeeshop.view.menu;

import com.coffeeshop.layout.MainLayout;
import com.coffeeshop.model.DanhMuc;
import com.coffeeshop.model.SanPham;
import com.coffeeshop.service.DanhMucService;
import com.coffeeshop.service.SanPhamService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "menu", layout = MainLayout.class)
@PageTitle("Thực đơn | Coffee Shop")
public class MenuView extends VerticalLayout {

    private final DanhMucService danhMucService = new DanhMucService();
    private final SanPhamService sanPhamService = new SanPhamService();

    // Thành phần quản lý danh mục
    private final Grid<DanhMuc> categoryGrid =
            new Grid<>(DanhMuc.class, false);
    private final Paragraph categoryCount = new Paragraph();

    // Thành phần quản lý sản phẩm
    private final Grid<SanPham> productGrid =
            new Grid<>(SanPham.class, false);
    private final Paragraph productCount = new Paragraph();

    private final TextField searchField =
            new TextField("Tìm kiếm sản phẩm");

    private final ComboBox<DanhMuc> categoryFilter =
            new ComboBox<>("Danh mục");

    private final Select<String> statusFilter =
            new Select<>();

    private List<SanPham> allProducts = List.of();

    public MenuView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("Quản lý thực đơn");
        Paragraph description =
                new Paragraph("Quản lý danh mục và sản phẩm của quán.");

        TabSheet tabSheet = new TabSheet();
        tabSheet.setWidthFull();

        tabSheet.add("Danh mục", buildCategoryTab());
        tabSheet.add("Sản phẩm", buildProductTab());

        add(title, description, tabSheet);

        loadCategories();
        loadProducts();
    }

    // ==================== QUẢN LÝ DANH MỤC ====================

    private VerticalLayout buildCategoryTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);
        layout.setWidthFull();

        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);

        categoryCount.setText("Tổng số danh mục: 0");

        Button addButton = new Button("Thêm danh mục");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(
                event -> openCategoryDialog(null)
        );

        toolbar.add(categoryCount, addButton);

        categoryGrid.addColumn(DanhMuc::getMaDanhMuc)
                .setHeader("Mã danh mục")
                .setAutoWidth(true);

        categoryGrid.addColumn(DanhMuc::getTenDanhMuc)
                .setHeader("Tên danh mục")
                .setFlexGrow(1);

        categoryGrid.addColumn(category ->
                        category.getMoTa() == null
                                ? ""
                                : category.getMoTa())
                .setHeader("Mô tả")
                .setFlexGrow(2);

        categoryGrid.addComponentColumn(category -> {
            Button editButton = new Button("Sửa");
            editButton.addClickListener(
                    event -> openCategoryDialog(category)
            );

            Button deleteButton = new Button("Xóa");
            deleteButton.addThemeVariants(
                    ButtonVariant.LUMO_ERROR
            );
            deleteButton.addClickListener(
                    event -> confirmDeleteCategory(category)
            );

            return new HorizontalLayout(editButton, deleteButton);
        }).setHeader("Thao tác").setAutoWidth(true);

        categoryGrid.setWidthFull();

        layout.add(toolbar, categoryGrid);
        return layout;
    }

    private void loadCategories() {
        try {
            List<DanhMuc> categories = danhMucService.findAll();

            categoryGrid.setItems(categories);
            categoryCount.setText(
                    "Tổng số danh mục: " + categories.size()
            );

            categoryFilter.setItems(categories);
            categoryFilter.setItemLabelGenerator(
                    DanhMuc::getTenDanhMuc
            );

        } catch (SQLException e) {
            Notification.show(
                    "Không thể tải danh sách danh mục: " + e.getMessage(),
                    5000,
                    Notification.Position.MIDDLE
            );
        }
    }

    private void openCategoryDialog(DanhMuc category) {
        boolean isEdit = category != null;

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(
                isEdit ? "Cập nhật danh mục" : "Thêm danh mục mới"
        );
        dialog.setWidth("450px");

        TextField idField = new TextField("Mã danh mục");
        idField.setWidthFull();
        idField.setMaxLength(50);
        idField.setRequired(true);

        TextField nameField = new TextField("Tên danh mục");
        nameField.setWidthFull();
        nameField.setMaxLength(100);
        nameField.setRequired(true);

        TextArea descriptionField = new TextArea("Mô tả");
        descriptionField.setWidthFull();
        descriptionField.setMaxLength(255);

        if (isEdit) {
            idField.setValue(category.getMaDanhMuc());
            idField.setReadOnly(true);
            nameField.setValue(category.getTenDanhMuc());
            descriptionField.setValue(
                    category.getMoTa() == null ? "" : category.getMoTa()
            );
        }

        Button saveButton = new Button("Lưu", event -> {
            String id = idField.getValue().trim();
            String name = nameField.getValue().trim();
            String description = descriptionField.getValue().trim();

            if (id.isEmpty() || name.isEmpty()) {
                Notification.show(
                        "Vui lòng nhập đầy đủ mã và tên danh mục."
                );
                return;
            }

            DanhMuc newCategory = new DanhMuc(
                    id,
                    name,
                    description.isEmpty() ? null : description
            );

            try {
                if (isEdit) {
                    danhMucService.update(newCategory);
                    Notification.show("Cập nhật danh mục thành công.");
                } else {
                    danhMucService.create(newCategory);
                    Notification.show("Thêm danh mục thành công.");
                }

                dialog.close();
                loadCategories();

            } catch (IllegalArgumentException e) {
                Notification.show(
                        e.getMessage(),
                        4000,
                        Notification.Position.MIDDLE
                );

            } catch (SQLException e) {
                Notification.show(
                        "Không thể lưu danh mục: " + e.getMessage(),
                        5000,
                        Notification.Position.MIDDLE
                );
            }
        });

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(
                "Hủy",
                event -> dialog.close()
        );

        VerticalLayout form = new VerticalLayout(
                idField,
                nameField,
                descriptionField,
                new HorizontalLayout(saveButton, cancelButton)
        );

        form.setPadding(false);
        dialog.add(form);
        dialog.open();
    }

    private void confirmDeleteCategory(DanhMuc category) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Xác nhận xóa danh mục");

        Paragraph message = new Paragraph(
                "Bạn có chắc chắn muốn xóa danh mục \""
                        + category.getTenDanhMuc()
                        + "\" không?"
        );

        Button deleteButton = new Button("Xóa", event -> {
            try {
                boolean deleted = danhMucService.delete(
                        category.getMaDanhMuc()
                );

                if (deleted) {
                    Notification.show("Xóa danh mục thành công.");
                } else {
                    Notification.show(
                            "Không tìm thấy danh mục cần xóa."
                    );
                }

                dialog.close();
                loadCategories();

            } catch (SQLException e) {
                Notification.show(
                        "Không thể xóa danh mục. Có thể danh mục đang "
                                + "được sử dụng bởi sản phẩm.",
                        5000,
                        Notification.Position.MIDDLE
                );
                dialog.close();

            } catch (IllegalArgumentException e) {
                Notification.show(e.getMessage());
                dialog.close();
            }
        });

        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        Button cancelButton = new Button(
                "Hủy",
                event -> dialog.close()
        );

        dialog.add(message);
        dialog.getFooter().add(deleteButton, cancelButton);
        dialog.open();
    }

    // ==================== QUẢN LÝ SẢN PHẨM ====================

    private VerticalLayout buildProductTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(true);
        layout.setSpacing(true);
        layout.setWidthFull();

        H3 heading = new H3("Danh sách sản phẩm");

        searchField.setPlaceholder("Nhập tên sản phẩm...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("250px");

        categoryFilter.setPlaceholder("Tất cả danh mục");
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.setWidth("200px");

        statusFilter.setLabel("Trạng thái");
        statusFilter.setItems(
                "Tất cả trạng thái",
                "Đang bán",
                "Ngừng kinh doanh"
        );
        statusFilter.setValue("Tất cả trạng thái");
        statusFilter.setWidth("200px");

        searchField.addValueChangeListener(
                event -> applyProductFilters()
        );
        categoryFilter.addValueChangeListener(
                event -> applyProductFilters()
        );
        statusFilter.addValueChangeListener(
                event -> applyProductFilters()
        );

        Button addButton = new Button("Thêm sản phẩm");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(
                event -> openProductDialog(null)
        );

        HorizontalLayout filters = new HorizontalLayout(
                searchField,
                categoryFilter,
                statusFilter
        );
        filters.setAlignItems(Alignment.END);
        filters.setWidthFull();
        filters.setFlexGrow(1, searchField);

        HorizontalLayout toolbar = new HorizontalLayout(
                productCount,
                addButton
        );
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(
                JustifyContentMode.BETWEEN
        );

        productGrid.addColumn(SanPham::getMaSanPham)
                .setHeader("Mã SP")
                .setAutoWidth(true);

        productGrid.addColumn(SanPham::getTenSanPham)
                .setHeader("Tên sản phẩm")
                .setFlexGrow(2);

        productGrid.addColumn(product -> {
            try {
                DanhMuc category =
                        danhMucService.findById(product.getMaDanhMuc());

                return category == null
                        ? "Không xác định"
                        : category.getTenDanhMuc();

            } catch (SQLException e) {
                return "Không xác định";
            }
        }).setHeader("Danh mục").setFlexGrow(1);

        productGrid.addColumn(product ->
                        product.getDonGia() == null
                                ? ""
                                : product.getDonGia().toPlainString() + " đ")
                .setHeader("Đơn giá")
                .setAutoWidth(true);

        productGrid.addColumn(SanPham::getTrangThai)
                .setHeader("Trạng thái")
                .setAutoWidth(true);

        productGrid.addComponentColumn(product -> {
            Button editButton = new Button("Sửa");
            editButton.addClickListener(
                    event -> openProductDialog(product)
            );

            String nextStatus =
                    "Đang bán".equals(product.getTrangThai())
                            ? "Ngừng kinh doanh"
                            : "Đang bán";

            Button statusButton = new Button(
                    nextStatus,
                    event -> changeProductStatus(product, nextStatus)
            );

            if ("Đang bán".equals(nextStatus)) {
                statusButton.addThemeVariants(
                        ButtonVariant.LUMO_SUCCESS
                );
            } else {
                statusButton.addThemeVariants(
                        ButtonVariant.LUMO_ERROR
                );
            }

            return new HorizontalLayout(editButton, statusButton);
        }).setHeader("Thao tác").setAutoWidth(true);

        productGrid.setWidthFull();

        layout.add(
                heading,
                filters,
                toolbar,
                productGrid
        );

        return layout;
    }

    private void loadProducts() {
        try {
            allProducts = sanPhamService.findAll();
            applyProductFilters();

        } catch (SQLException e) {
            Notification.show(
                    "Không thể tải danh sách sản phẩm: " + e.getMessage(),
                    5000,
                    Notification.Position.MIDDLE
            );
        }
    }

    private void applyProductFilters() {
        String keyword = searchField.getValue() == null
                ? ""
                : searchField.getValue().trim().toLowerCase();

        DanhMuc selectedCategory = categoryFilter.getValue();
        String selectedStatus = statusFilter.getValue();

        List<SanPham> filteredProducts = allProducts.stream()
                .filter(product ->
                        product.getTenSanPham() != null
                                && product.getTenSanPham()
                                .toLowerCase()
                                .contains(keyword)
                )
                .filter(product ->
                        selectedCategory == null
                                || selectedCategory.getMaDanhMuc()
                                .equals(product.getMaDanhMuc())
                )
                .filter(product ->
                        selectedStatus == null
                                || "Tất cả trạng thái".equals(selectedStatus)
                                || selectedStatus.equals(
                                        product.getTrangThai()
                                )
                )
                .collect(Collectors.toList());

        productGrid.setItems(filteredProducts);

        productCount.setText(
                "Hiển thị " + filteredProducts.size()
                        + " / " + allProducts.size() + " sản phẩm"
        );
    }

    private void openProductDialog(SanPham product) {
        boolean isEdit = product != null;

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(
                isEdit ? "Cập nhật sản phẩm" : "Thêm sản phẩm mới"
        );
        dialog.setWidth("500px");

        TextField nameField = new TextField("Tên sản phẩm");
        nameField.setWidthFull();
        nameField.setMaxLength(100);
        nameField.setRequired(true);

        ComboBox<DanhMuc> categoryField =
                new ComboBox<>("Danh mục");
        categoryField.setWidthFull();
        categoryField.setItems(categoryFilter.getListDataView()
                .getItems().toList());
        categoryField.setItemLabelGenerator(
                DanhMuc::getTenDanhMuc
        );
        categoryField.setRequired(true);

        TextField priceField = new TextField("Đơn giá (VNĐ)");
        priceField.setWidthFull();
        priceField.setPlaceholder("Ví dụ: 25000");
        priceField.setRequired(true);

        Select<String> statusField = new Select<>();
        statusField.setLabel("Trạng thái");
        statusField.setItems("Đang bán", "Ngừng kinh doanh");
        statusField.setValue("Đang bán");
        statusField.setWidthFull();

        TextArea descriptionField = new TextArea("Mô tả");
        descriptionField.setWidthFull();

        TextField imageField = new TextField("Đường dẫn hình ảnh");
        imageField.setWidthFull();
        imageField.setMaxLength(500);

        if (isEdit) {
            nameField.setValue(
                    product.getTenSanPham() == null
                            ? ""
                            : product.getTenSanPham()
            );

            try {
                DanhMuc category =
                        danhMucService.findById(product.getMaDanhMuc());

                if (category != null) {
                    categoryField.setValue(category);
                }
            } catch (SQLException e) {
                Notification.show(
                        "Không thể tải danh mục sản phẩm."
                );
            }

            priceField.setValue(
                    product.getDonGia() == null
                            ? ""
                            : product.getDonGia().toPlainString()
            );

            statusField.setValue(product.getTrangThai());

            descriptionField.setValue(
                    product.getMoTa() == null ? "" : product.getMoTa()
            );

            imageField.setValue(
                    product.getHinhAnh() == null
                            ? ""
                            : product.getHinhAnh()
            );
        }

        Button saveButton = new Button("Lưu", event -> {
            String name = nameField.getValue().trim();
            DanhMuc selectedCategory = categoryField.getValue();
            String priceText = priceField.getValue().trim();

            if (name.isEmpty()
                    || selectedCategory == null
                    || priceText.isEmpty()) {
                Notification.show(
                        "Vui lòng nhập đầy đủ tên, danh mục và đơn giá."
                );
                return;
            }

            BigDecimal price;

            try {
                price = new BigDecimal(
                        priceText.replace(",", ".")
                );

                if (price.compareTo(BigDecimal.ZERO) <= 0) {
                    Notification.show(
                            "Đơn giá phải lớn hơn 0."
                    );
                    return;
                }

            } catch (NumberFormatException e) {
                Notification.show(
                        "Đơn giá không hợp lệ. Vui lòng nhập số."
                );
                return;
            }

            SanPham newProduct = new SanPham();

            if (isEdit) {
                newProduct.setMaSanPham(
                        product.getMaSanPham()
                );
            }

            newProduct.setTenSanPham(name);
            newProduct.setMaDanhMuc(
                    selectedCategory.getMaDanhMuc()
            );
            newProduct.setDonGia(price);
            newProduct.setTrangThai(statusField.getValue());

            String description =
                    descriptionField.getValue().trim();
            newProduct.setMoTa(
                    description.isEmpty() ? null : description
            );

            String image = imageField.getValue().trim();
            newProduct.setHinhAnh(
                    image.isEmpty() ? null : image
            );

            try {
                if (isEdit) {
                    boolean updated = sanPhamService.update(newProduct);

                    if (updated) {
                        Notification.show(
                                "Cập nhật sản phẩm thành công."
                        );
                    } else {
                        Notification.show(
                                "Không tìm thấy sản phẩm cần cập nhật."
                        );
                    }

                } else {
                    sanPhamService.create(newProduct);
                    Notification.show(
                            "Thêm sản phẩm thành công."
                    );
                }

                dialog.close();
                loadProducts();

            } catch (IllegalArgumentException e) {
                Notification.show(
                        e.getMessage(),
                        4000,
                        Notification.Position.MIDDLE
                );

            } catch (SQLException e) {
                Notification.show(
                        "Không thể lưu sản phẩm: " + e.getMessage(),
                        5000,
                        Notification.Position.MIDDLE
                );
            }
        });

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button(
                "Hủy",
                event -> dialog.close()
        );

        VerticalLayout form = new VerticalLayout(
                nameField,
                categoryField,
                priceField,
                statusField,
                descriptionField,
                imageField,
                new HorizontalLayout(saveButton, cancelButton)
        );

        form.setPadding(false);
        form.setSpacing(true);

        dialog.add(form);
        dialog.open();
    }

    private void changeProductStatus(
            SanPham product,
            String newStatus
    ) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Xác nhận thay đổi trạng thái");

        dialog.add(new Paragraph(
                "Bạn có chắc chắn muốn chuyển sản phẩm \""
                        + product.getTenSanPham()
                        + "\" sang trạng thái \""
                        + newStatus + "\" không?"
        ));

        Button confirmButton = new Button("Xác nhận", event -> {
            try {
                boolean updated = sanPhamService.updateStatus(
                        product.getMaSanPham(),
                        newStatus
                );

                if (updated) {
                    Notification.show(
                            "Cập nhật trạng thái sản phẩm thành công."
                    );
                } else {
                    Notification.show(
                            "Không tìm thấy sản phẩm cần cập nhật."
                    );
                }

                dialog.close();
                loadProducts();

            } catch (IllegalArgumentException e) {
                Notification.show(e.getMessage());
                dialog.close();

            } catch (SQLException e) {
                Notification.show(
                        "Không thể cập nhật trạng thái: " + e.getMessage(),
                        5000,
                        Notification.Position.MIDDLE
                );
                dialog.close();
            }
        });

        confirmButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        Button cancelButton = new Button(
                "Hủy",
                event -> dialog.close()
        );

        dialog.getFooter().add(confirmButton, cancelButton);
        dialog.open();
    }
}
