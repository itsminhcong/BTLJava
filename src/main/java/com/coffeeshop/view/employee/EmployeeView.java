package com.coffeeshop.view.employee;

import com.coffeeshop.layout.MainLayout;
import com.coffeeshop.model.NhanVien;
import com.coffeeshop.model.VaiTro;
import com.coffeeshop.service.NhanVienService;
import com.coffeeshop.service.TaiKhoanService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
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
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "employees", layout = MainLayout.class)
@PageTitle("Quản lý nhân viên | Quán cà phê")
public class EmployeeView extends VerticalLayout {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NhanVienService nhanVienService = new NhanVienService();
    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    private final Grid<NhanVien> grid = new Grid<>(NhanVien.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> roleFilter = new ComboBox<>();

    private final Span totalValue = new Span("0");
    private final Span activeValue = new Span("0");
    private final Span inactiveValue = new Span("0");
    private final Span accountValue = new Span("0");

    private List<NhanVien> allEmployees = new ArrayList<>();
    private List<VaiTro> allRoles = new ArrayList<>();

    public EmployeeView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "var(--coffee-background)");

        add(createHeader(), createSummaryCards(), createToolbar(), createGrid());
        loadData();
    }

    private HorizontalLayout createHeader() {
        H2 title = new H2("Quản lý nhân viên");
        title.getStyle()
                .set("margin", "0")
                .set("color", "#5D4037")
                .set("font-weight", "800");

        Span subtitle = new Span("Quản lý hồ sơ nhân viên, vai trò và tài khoản đăng nhập hệ thống");
        subtitle.getStyle()
                .set("color", "#7E6B5E")
                .set("font-size", "14px");

        VerticalLayout titleBox = new VerticalLayout(title, subtitle);
        titleBox.setPadding(false);
        titleBox.setSpacing(false);

        Button addButton = new Button("Thêm nhân viên", new Icon(VaadinIcon.PLUS), e -> openCreateDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button refreshButton = new Button("Làm mới", new Icon(VaadinIcon.REFRESH), e -> loadData());
        refreshButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout actions = new HorizontalLayout(refreshButton, addButton);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(titleBox, actions);
        header.setWidthFull();
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        return header;
    }

    private HorizontalLayout createSummaryCards() {
        HorizontalLayout cards = new HorizontalLayout(
                createStatCard("Tổng nhân viên", totalValue, "#6F4E37"),
                createStatCard("Đang làm việc", activeValue, "#2E7D32"),
                createStatCard("Đã nghỉ việc", inactiveValue, "#C62828"),
                createStatCard("Đã có tài khoản", accountValue, "#1565C0")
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
        searchField.setPlaceholder("Tìm theo mã NV, họ tên, SĐT, tài khoản...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> applyFilter());
        searchField.setWidth("340px");

        statusFilter.setLabel("Trạng thái");
        statusFilter.setItems("Tất cả", "Đang làm", "Nghỉ việc");
        statusFilter.setValue("Tất cả");
        statusFilter.addValueChangeListener(e -> applyFilter());
        statusFilter.setWidth("170px");

        roleFilter.setLabel("Vai trò");
        roleFilter.setItems("Tất cả");
        roleFilter.setValue("Tất cả");
        roleFilter.addValueChangeListener(e -> applyFilter());
        roleFilter.setWidth("180px");

        HorizontalLayout toolbar = new HorizontalLayout(searchField, statusFilter, roleFilter);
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

        grid.addColumn(NhanVien::getMaNhanVien)
                .setHeader("Mã NV")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(NhanVien::getHoTen)
                .setHeader("Họ và tên")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(1);

        grid.addColumn(NhanVien::getGioiTinh)
                .setHeader("Giới tính")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(nv -> nv.getNgaySinh() == null ? "-" : nv.getNgaySinh().format(DATE_FORMATTER))
                .setHeader("Ngày sinh")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(nv -> nv.getSdt() == null || nv.getSdt().isBlank() ? "-" : nv.getSdt())
                .setHeader("SĐT")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(nv -> nv.getNgayVaoLam() == null ? "-" : nv.getNgayVaoLam().format(DATE_FORMATTER))
                .setHeader("Ngày vào làm")
                .setSortable(true)
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(nv -> nv.getTenTaiKhoan() == null ? "Chưa cấp" : nv.getTenTaiKhoan())
                .setHeader("Tài khoản")
                .setAutoWidth(true)
                .setFlexGrow(0);

        grid.addColumn(nv -> nv.getTenVaiTro() == null ? "-" : nv.getTenVaiTro())
                .setHeader("Vai trò")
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

    private Span createStatusBadge(NhanVien nv) {
        boolean isActive = "Đang làm".equals(nv.getTrangThai());
        Span badge = new Span(nv.getTrangThai() == null ? "" : nv.getTrangThai());
        badge.getStyle()
                .set("padding", "4px 10px")
                .set("border-radius", "999px")
                .set("font-size", "12px")
                .set("font-weight", "600")
                .set("background-color", isActive ? "#E8F5E9" : "#FFEBEE")
                .set("color", isActive ? "#2E7D32" : "#C62828");
        return badge;
    }

    private HorizontalLayout createActionButtons(NhanVien nv) {
        Button viewBtn = new Button(new Icon(VaadinIcon.EYE), e -> openDetailDialog(nv));
        viewBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        viewBtn.setTooltipText("Xem chi tiết");

        Button editBtn = new Button(new Icon(VaadinIcon.EDIT), e -> openEditDialog(nv));
        editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        editBtn.setTooltipText("Chỉnh sửa");

        Button accountBtn;
        if (nv.getMaTaiKhoan() == null || nv.getMaTaiKhoan().isBlank()) {
            accountBtn = new Button(new Icon(VaadinIcon.USER_CHECK), e -> openAssignAccountDialog(nv));
            accountBtn.setTooltipText("Cấp tài khoản");
        } else {
            accountBtn = new Button(new Icon(VaadinIcon.KEY), e -> openResetPasswordDialog(nv));
            accountBtn.setTooltipText("Đặt lại mật khẩu");
        }
        accountBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        boolean isActive = "Đang làm".equals(nv.getTrangThai());
        Button statusBtn = new Button(
                new Icon(isActive ? VaadinIcon.BAN : VaadinIcon.CHECK_CIRCLE),
                e -> openStatusDialog(nv)
        );
        statusBtn.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_SMALL,
                isActive ? ButtonVariant.LUMO_ERROR : ButtonVariant.LUMO_SUCCESS
        );
        statusBtn.setTooltipText(isActive ? "Đánh dấu nghỉ việc" : "Cho làm lại");

        HorizontalLayout actions = new HorizontalLayout(viewBtn, editBtn, accountBtn, statusBtn);
        actions.setSpacing(false);
        return actions;
    }

    private void loadData() {
        try {
            allRoles = nhanVienService.findAllRoles();
            List<String> roleOptions = new ArrayList<>();
            roleOptions.add("Tất cả");
            for (VaiTro role : allRoles) {
                roleOptions.add(role.getTenVaiTro());
            }
            roleOptions.add("Chưa có tài khoản");
            String previousRole = roleFilter.getValue();
            roleFilter.setItems(roleOptions);
            roleFilter.setValue(roleOptions.contains(previousRole) ? previousRole : "Tất cả");

            allEmployees = nhanVienService.findAll();
            updateSummaryCards();
            applyFilter();
        } catch (SQLException exception) {
            showError("Không thể tải danh sách nhân viên: " + exception.getMessage());
        }
    }

    private void updateSummaryCards() {
        long total = allEmployees.size();
        long active = allEmployees.stream().filter(nv -> "Đang làm".equals(nv.getTrangThai())).count();
        long inactive = allEmployees.stream().filter(nv -> "Nghỉ việc".equals(nv.getTrangThai())).count();
        long hasAccount = allEmployees.stream()
                .filter(nv -> nv.getMaTaiKhoan() != null && !nv.getMaTaiKhoan().isBlank())
                .count();

        totalValue.setText(String.valueOf(total));
        activeValue.setText(String.valueOf(active));
        inactiveValue.setText(String.valueOf(inactive));
        accountValue.setText(String.valueOf(hasAccount));
    }

    private void applyFilter() {
        String keyword = searchField.getValue() == null ? "" : searchField.getValue().trim().toLowerCase();
        String status = statusFilter.getValue();
        String role = roleFilter.getValue();

        List<NhanVien> filtered = allEmployees.stream().filter(nv -> {
            boolean matchStatus = status == null || "Tất cả".equals(status)
                    || status.equals(nv.getTrangThai());

            boolean matchRole;
            if (role == null || "Tất cả".equals(role)) {
                matchRole = true;
            } else if ("Chưa có tài khoản".equals(role)) {
                matchRole = nv.getMaTaiKhoan() == null || nv.getMaTaiKhoan().isBlank();
            } else {
                matchRole = role.equals(nv.getTenVaiTro());
            }

            boolean matchKeyword = keyword.isEmpty()
                    || containsIgnoreCase(nv.getMaNhanVien(), keyword)
                    || containsIgnoreCase(nv.getHoTen(), keyword)
                    || containsIgnoreCase(nv.getSdt(), keyword)
                    || containsIgnoreCase(nv.getTenTaiKhoan(), keyword);

            return matchStatus && matchRole && matchKeyword;
        }).collect(Collectors.toList());

        grid.setItems(filtered);
    }

    private void openCreateDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Thêm nhân viên mới");
        dialog.setWidth("680px");

        TextField maNV = new TextField("Mã nhân viên");
        maNV.setRequiredIndicatorVisible(true);
        try {
            maNV.setValue(nhanVienService.generateNextEmployeeId());
        } catch (SQLException ignored) {
        }

        TextField hoTen = new TextField("Họ và tên");
        hoTen.setRequiredIndicatorVisible(true);

        ComboBox<String> gioiTinh = new ComboBox<>("Giới tính");
        gioiTinh.setItems("Nam", "Nữ", "Khác");
        gioiTinh.setValue("Nam");
        gioiTinh.setRequiredIndicatorVisible(true);

        DatePicker ngaySinh = new DatePicker("Ngày sinh");

        TextField sdt = new TextField("Số điện thoại");
        sdt.setPlaceholder("Ví dụ: 0901234567");

        TextField diaChi = new TextField("Địa chỉ");

        DatePicker ngayVaoLam = new DatePicker("Ngày vào làm");
        ngayVaoLam.setValue(LocalDate.now());
        ngayVaoLam.setRequiredIndicatorVisible(true);

        ComboBox<String> trangThai = new ComboBox<>("Trạng thái");
        trangThai.setItems("Đang làm", "Nghỉ việc");
        trangThai.setValue("Đang làm");
        trangThai.setRequiredIndicatorVisible(true);

        FormLayout employeeForm = new FormLayout(
                maNV, hoTen, gioiTinh, ngaySinh, sdt, diaChi, ngayVaoLam, trangThai
        );
        employeeForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2)
        );

        Checkbox createAccountCheck = new Checkbox("Tạo tài khoản đăng nhập liên kết cho nhân viên này");
        createAccountCheck.setValue(true);

        TextField usernameField = new TextField("Tên tài khoản");
        usernameField.setRequiredIndicatorVisible(true);

        PasswordField passwordField = new PasswordField("Mật khẩu");
        passwordField.setRequiredIndicatorVisible(true);
        passwordField.setHelperText("Tối thiểu 6 ký tự (được mã hóa PBKDF2)");

        ComboBox<VaiTro> roleCombo = new ComboBox<>("Vai trò");
        roleCombo.setItems(allRoles);
        roleCombo.setItemLabelGenerator(VaiTro::getTenVaiTro);
        roleCombo.setRequiredIndicatorVisible(true);
        if (!allRoles.isEmpty()) {
            VaiTro defaultStaff = allRoles.stream()
                    .filter(r -> "VT02".equals(r.getMaVaiTro()))
                    .findFirst()
                    .orElse(allRoles.get(0));
            roleCombo.setValue(defaultStaff);
        }

        FormLayout accountForm = new FormLayout(usernameField, passwordField, roleCombo);
        accountForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2)
        );
        accountForm.setColspan(roleCombo, 2);

        createAccountCheck.addValueChangeListener(e -> accountForm.setVisible(Boolean.TRUE.equals(e.getValue())));

        VerticalLayout content = new VerticalLayout(employeeForm, createAccountCheck, accountForm);
        content.setPadding(false);
        content.setSpacing(true);
        dialog.add(content);

        Button saveBtn = new Button("Lưu nhân viên", e -> {
            NhanVien nv = new NhanVien();
            nv.setMaNhanVien(maNV.getValue());
            nv.setHoTen(hoTen.getValue());
            nv.setGioiTinh(gioiTinh.getValue());
            nv.setNgaySinh(ngaySinh.getValue());
            nv.setSdt(sdt.getValue());
            nv.setDiaChi(diaChi.getValue());
            nv.setNgayVaoLam(ngayVaoLam.getValue());
            nv.setTrangThai(trangThai.getValue());

            boolean createAcc = Boolean.TRUE.equals(createAccountCheck.getValue());
            String selectedRole = roleCombo.getValue() == null ? null : roleCombo.getValue().getMaVaiTro();

            try {
                nhanVienService.createEmployee(
                        nv, createAcc, usernameField.getValue(), passwordField.getValue(), selectedRole
                );
                dialog.close();
                loadData();
                showSuccess("Thêm nhân viên thành công.");
            } catch (IllegalArgumentException | SQLException | GeneralSecurityException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openEditDialog(NhanVien nv) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Cập nhật nhân viên: " + nv.getMaNhanVien());
        dialog.setWidth("640px");

        TextField maNV = new TextField("Mã nhân viên");
        maNV.setValue(nv.getMaNhanVien());
        maNV.setReadOnly(true);

        TextField hoTen = new TextField("Họ và tên");
        hoTen.setValue(nv.getHoTen() == null ? "" : nv.getHoTen());
        hoTen.setRequiredIndicatorVisible(true);

        ComboBox<String> gioiTinh = new ComboBox<>("Giới tính");
        gioiTinh.setItems("Nam", "Nữ", "Khác");
        gioiTinh.setValue(nv.getGioiTinh());

        DatePicker ngaySinh = new DatePicker("Ngày sinh");
        ngaySinh.setValue(nv.getNgaySinh());

        TextField sdt = new TextField("Số điện thoại");
        sdt.setValue(nv.getSdt() == null ? "" : nv.getSdt());

        TextField diaChi = new TextField("Địa chỉ");
        diaChi.setValue(nv.getDiaChi() == null ? "" : nv.getDiaChi());

        DatePicker ngayVaoLam = new DatePicker("Ngày vào làm");
        ngayVaoLam.setValue(nv.getNgayVaoLam());

        ComboBox<String> trangThai = new ComboBox<>("Trạng thái");
        trangThai.setItems("Đang làm", "Nghỉ việc");
        trangThai.setValue(nv.getTrangThai());

        FormLayout form = new FormLayout(
                maNV, hoTen, gioiTinh, ngaySinh, sdt, diaChi, ngayVaoLam, trangThai
        );
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2)
        );

        VerticalLayout content = new VerticalLayout(form);
        content.setPadding(false);

        ComboBox<VaiTro> roleCombo = new ComboBox<>("Vai trò tài khoản (" + nv.getTenTaiKhoan() + ")");
        ComboBox<String> accountStatusCombo = new ComboBox<>("Trạng thái tài khoản");
        boolean hasAccount = nv.getMaTaiKhoan() != null && !nv.getMaTaiKhoan().isBlank();
        if (hasAccount) {
            roleCombo.setItems(allRoles);
            roleCombo.setItemLabelGenerator(VaiTro::getTenVaiTro);
            allRoles.stream()
                    .filter(r -> r.getMaVaiTro().equals(nv.getMaVaiTro()))
                    .findFirst()
                    .ifPresent(roleCombo::setValue);

            accountStatusCombo.setItems("Hoạt động", "Bị khóa");
            accountStatusCombo.setValue(
                    nv.getTrangThaiTaiKhoan() != null && nv.getTrangThaiTaiKhoan() == 1 ? "Hoạt động" : "Bị khóa"
            );

            FormLayout accForm = new FormLayout(roleCombo, accountStatusCombo);
            accForm.setResponsiveSteps(
                    new FormLayout.ResponsiveStep("0", 1),
                    new FormLayout.ResponsiveStep("480px", 2)
            );
            content.add(accForm);
        }

        dialog.add(content);

        Button saveBtn = new Button("Lưu thay đổi", e -> {
            nv.setHoTen(hoTen.getValue());
            nv.setGioiTinh(gioiTinh.getValue());
            nv.setNgaySinh(ngaySinh.getValue());
            nv.setSdt(sdt.getValue());
            nv.setDiaChi(diaChi.getValue());
            nv.setNgayVaoLam(ngayVaoLam.getValue());
            nv.setTrangThai(trangThai.getValue());

            String selectedRole = hasAccount && roleCombo.getValue() != null
                    ? roleCombo.getValue().getMaVaiTro() : null;
            Integer accStatus = hasAccount
                    ? ("Hoạt động".equals(accountStatusCombo.getValue()) ? 1 : 0) : null;

            try {
                nhanVienService.updateEmployee(nv, selectedRole, accStatus);
                dialog.close();
                loadData();
                showSuccess("Cập nhật thông tin nhân viên thành công.");
            } catch (IllegalArgumentException | SQLException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openDetailDialog(NhanVien nv) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hồ sơ nhân viên: " + nv.getHoTen());
        dialog.setWidth("500px");

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(true);
        info.add(
                createInfoRow("Mã nhân viên", nv.getMaNhanVien()),
                createInfoRow("Họ và tên", nv.getHoTen()),
                createInfoRow("Giới tính", nv.getGioiTinh()),
                createInfoRow("Ngày sinh", nv.getNgaySinh() == null ? "-" : nv.getNgaySinh().format(DATE_FORMATTER)),
                createInfoRow("Số điện thoại", nv.getSdt() == null || nv.getSdt().isBlank() ? "-" : nv.getSdt()),
                createInfoRow("Địa chỉ", nv.getDiaChi() == null || nv.getDiaChi().isBlank() ? "-" : nv.getDiaChi()),
                createInfoRow("Ngày vào làm", nv.getNgayVaoLam() == null ? "-" : nv.getNgayVaoLam().format(DATE_FORMATTER)),
                createInfoRow("Trạng thái", nv.getTrangThai()),
                createInfoRow("Tài khoản đăng nhập", nv.getTenTaiKhoan() == null ? "Chưa cấp" : nv.getTenTaiKhoan()),
                createInfoRow("Vai trò", nv.getTenVaiTro() == null ? "-" : nv.getTenVaiTro()),
                createInfoRow("Trạng thái tài khoản", nv.getTrangThaiTaiKhoan() == null
                        ? "-" : (nv.getTrangThaiTaiKhoan() == 1 ? "Hoạt động" : "Bị khóa"))
        );

        dialog.add(info);
        dialog.getFooter().add(new Button("Đóng", e -> dialog.close()));
        dialog.open();
    }

    private HorizontalLayout createInfoRow(String label, String value) {
        Span labelSpan = new Span(label + ":");
        labelSpan.setWidth("170px");
        labelSpan.getStyle().set("color", "#7E6B5E").set("font-weight", "600");

        Span valueSpan = new Span(value == null ? "-" : value);
        valueSpan.getStyle().set("color", "#3E3028");

        HorizontalLayout row = new HorizontalLayout(labelSpan, valueSpan);
        row.setWidthFull();
        return row;
    }

    private void openAssignAccountDialog(NhanVien nv) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Cấp tài khoản cho " + nv.getHoTen());
        dialog.setWidth("420px");

        TextField usernameField = new TextField("Tên tài khoản");
        usernameField.setWidthFull();
        usernameField.setRequiredIndicatorVisible(true);

        PasswordField passwordField = new PasswordField("Mật khẩu");
        passwordField.setWidthFull();
        passwordField.setRequiredIndicatorVisible(true);
        passwordField.setHelperText("Tối thiểu 6 ký tự (được mã hóa PBKDF2)");

        ComboBox<VaiTro> roleCombo = new ComboBox<>("Vai trò");
        roleCombo.setWidthFull();
        roleCombo.setItems(allRoles);
        roleCombo.setItemLabelGenerator(VaiTro::getTenVaiTro);
        roleCombo.setRequiredIndicatorVisible(true);
        if (!allRoles.isEmpty()) {
            roleCombo.setValue(allRoles.get(allRoles.size() - 1));
        }

        VerticalLayout content = new VerticalLayout(usernameField, passwordField, roleCombo);
        content.setPadding(false);
        dialog.add(content);

        Button saveBtn = new Button("Cấp tài khoản", e -> {
            String maVaiTro = roleCombo.getValue() == null ? null : roleCombo.getValue().getMaVaiTro();
            try {
                nhanVienService.assignAccount(nv, usernameField.getValue(), passwordField.getValue(), maVaiTro);
                dialog.close();
                loadData();
                showSuccess("Đã cấp tài khoản thành công.");
            } catch (IllegalArgumentException | SQLException | GeneralSecurityException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openResetPasswordDialog(NhanVien nv) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Đặt lại mật khẩu: " + nv.getTenTaiKhoan());
        dialog.setWidth("400px");

        PasswordField newPassword = new PasswordField("Mật khẩu mới");
        newPassword.setWidthFull();
        newPassword.setRequiredIndicatorVisible(true);

        PasswordField confirmPassword = new PasswordField("Xác nhận mật khẩu mới");
        confirmPassword.setWidthFull();
        confirmPassword.setRequiredIndicatorVisible(true);

        VerticalLayout content = new VerticalLayout(newPassword, confirmPassword);
        content.setPadding(false);
        dialog.add(content);

        Button saveBtn = new Button("Cập nhật mật khẩu", e -> {
            if (!newPassword.getValue().equals(confirmPassword.getValue())) {
                showError("Mật khẩu xác nhận không khớp.");
                return;
            }
            try {
                taiKhoanService.resetPassword(nv.getMaTaiKhoan(), newPassword.getValue());
                dialog.close();
                showSuccess("Đã cập nhật mật khẩu (mã hóa PBKDF2).");
            } catch (IllegalArgumentException | SQLException | GeneralSecurityException ex) {
                showError(ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        dialog.getFooter().add(new Button("Hủy", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openStatusDialog(NhanVien nv) {
        boolean isActive = "Đang làm".equals(nv.getTrangThai());
        String newStatus = isActive ? "Nghỉ việc" : "Đang làm";

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Xác nhận cập nhật trạng thái");
        dialog.setWidth("420px");

        Span message = new Span("Bạn có chắc muốn chuyển trạng thái nhân viên \"" + nv.getHoTen()
                + "\" từ \"" + nv.getTrangThai() + "\" sang \"" + newStatus + "\"?");

        Checkbox syncAccount = new Checkbox(
                isActive ? "Đồng thời khóa tài khoản đăng nhập liên kết"
                        : "Đồng thời mở khóa tài khoản đăng nhập liên kết"
        );
        boolean hasAccount = nv.getMaTaiKhoan() != null && !nv.getMaTaiKhoan().isBlank();
        syncAccount.setValue(hasAccount);
        syncAccount.setVisible(hasAccount);

        VerticalLayout content = new VerticalLayout(message, syncAccount);
        content.setPadding(false);
        dialog.add(content);

        Button confirmBtn = new Button("Xác nhận", e -> {
            try {
                nhanVienService.updateStatus(nv, newStatus, hasAccount && Boolean.TRUE.equals(syncAccount.getValue()));
                dialog.close();
                loadData();
                showSuccess("Đã cập nhật trạng thái nhân viên.");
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

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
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
