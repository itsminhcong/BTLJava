package com.coffeeshop.view.order;

import com.coffeeshop.model.PhuongThucThanhToan;
import com.coffeeshop.service.PhuongThucThanhToanService;
import com.coffeeshop.dao.NhanVienDAO;
import com.coffeeshop.layout.MainLayout;
import com.coffeeshop.model.Ban;
import com.coffeeshop.model.ChiTietDonHang;
import com.coffeeshop.model.DonHang;
import com.coffeeshop.model.NhanVien;
import com.coffeeshop.model.SanPham;
import com.coffeeshop.service.BanService;
import com.coffeeshop.service.DonHangService;
import com.coffeeshop.service.SanPhamService;
import com.coffeeshop.view.payment.PaymentView;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "don-hang", layout = MainLayout.class)
@PageTitle("Quản lý đơn hàng | Quán cà phê")
public class CreateOrderView extends VerticalLayout {
    private final DonHangService dichVuDonHang = new DonHangService();
    private final PhuongThucThanhToanService dichVuPhuongThuc =
        new PhuongThucThanhToanService();
    private final BanService dichVuBan = new BanService();
    private final SanPhamService dichVuSanPham = new SanPhamService();
    private final Grid<DonHang> grid = new Grid<>(DonHang.class, false);
    private final TextField search = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private List<DonHang> allOrders = new ArrayList<>();

    public CreateOrderView() {
        setSizeFull();
        setPadding(true);

        H1 title = new H1("Quản lý đơn hàng");
        Button create = new Button("Tạo đơn hàng", event -> moHopThoaiTaoDon());

        search.setPlaceholder("Tìm theo mã đơn hoặc bàn");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(event -> apDungBoLoc());

        statusFilter.setItems("Tất cả", "Chờ thanh toán", "Đang xử lý", "Đã thanh toán");
        statusFilter.setValue("Tất cả");
        statusFilter.addValueChangeListener(event -> apDungBoLoc());

        HorizontalLayout toolbar = new HorizontalLayout(search, statusFilter, create);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);

        grid.addColumn(DonHang::getMaDonHang).setHeader("Mã").setAutoWidth(true).setSortable(true);
        grid.addColumn(DonHang::getTenBan).setHeader("Bàn").setAutoWidth(true);
        grid.addColumn(DonHang::getTenNhanVien).setHeader("Nhân viên").setAutoWidth(true);
        grid.addColumn(order -> order.getNgayTao() == null ? "" :
                order.getNgayTao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .setHeader("Ngày tạo").setAutoWidth(true);
        grid.addColumn(DonHang::getTrangThai).setHeader("Trạng thái").setAutoWidth(true);
        grid.addColumn(order -> formatMoney(order.getTongTien()))
                .setHeader("Tổng tiền").setAutoWidth(true);
        grid.addComponentColumn(order -> {
            HorizontalLayout actions = new HorizontalLayout();
            Button detail = new Button("Xem chi tiết", event -> moChiTietDon(order));
            Button pay = new Button("Thanh toán", event -> moHopThoaiThanhToan(order));
            pay.setEnabled(!"Đã thanh toán".equals(order.getTrangThai()));
            Button delete = new Button("Xóa", event -> xoaDonHang(order));
            delete.setEnabled(!"Đã thanh toán".equals(order.getTrangThai()));
            actions.add(detail, pay, delete);
            return actions;
        }).setHeader("Thao tác").setAutoWidth(true);
        grid.setSizeFull();

        VerticalLayout orderContent = new VerticalLayout(title, toolbar, grid);
        orderContent.setSizeFull();
        orderContent.setPadding(false);
        orderContent.setSpacing(true);

        PaymentView paymentContent = new PaymentView();
        paymentContent.setSizeFull();

        Tab orderTab = new Tab("Quản lý đơn hàng");
        Tab invoiceTab = new Tab("Quản lý hóa đơn");
        Tabs tabs = new Tabs(orderTab, invoiceTab);
        tabs.setWidthFull();

        Div tabContent = new Div(orderContent, paymentContent);
        tabContent.setSizeFull();

        paymentContent.setVisible(false);

        tabs.addSelectedChangeListener(event -> {
            boolean showOrders = event.getSelectedTab() == orderTab;
            orderContent.setVisible(showOrders);
            paymentContent.setVisible(!showOrders);
        });

        add(tabs, tabContent);
        expand(tabContent);
        lamMoiDanhSach();
    }

    private void lamMoiDanhSach() {
        try {
            allOrders = dichVuDonHang.findAll();
            apDungBoLoc();
        } catch (SQLException exception) {
            Notification.show("Không thể tải đơn hàng: " + exception.getMessage(),
                    4000, Notification.Position.BOTTOM_END);
        }
    }

    private void apDungBoLoc() {
        String keyword = search.getValue().trim().toLowerCase(Locale.ROOT);
        String status = statusFilter.getValue();
        List<DonHang> filtered = allOrders.stream().filter(order ->
                (status == null || "Tất cả".equals(status)
                        || status.equals(order.getTrangThai()))
                        && (keyword.isEmpty()
                        || String.valueOf(order.getMaDonHang()).contains(keyword)
                        || (order.getTenBan() != null
                        && order.getTenBan().toLowerCase().contains(keyword))))
                .collect(Collectors.toList());
        grid.setItems(filtered);
    }

    private void moHopThoaiTaoDon() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Tạo đơn hàng");
        dialog.setWidth("760px");

        ComboBox<NhanVien> employees = new ComboBox<>("Nhân viên");
        employees.setWidthFull();
        ComboBox<Ban> tables = new ComboBox<>("Bàn");
        tables.setWidthFull();
        ComboBox<SanPham> products = new ComboBox<>("Sản phẩm");
        products.setWidthFull();
        IntegerField quantity = new IntegerField("Số lượng");
        quantity.setMin(1);
        quantity.setValue(1);

        TextArea note = new TextArea("Ghi chú");
        note.setMaxLength(500);
        note.setWidthFull();
        List<ChiTietDonHang> details = new ArrayList<>();
        Grid<ChiTietDonHang> detailGrid = new Grid<>(ChiTietDonHang.class, false);
        detailGrid.addColumn(ChiTietDonHang::getTenSanPham).setHeader("Sản phẩm");
        detailGrid.addColumn(ChiTietDonHang::getSoLuong).setHeader("SL");
        detailGrid.addColumn(detail -> formatMoney(detail.getThanhTien())).setHeader("Thành tiền");
        Span total = new Span("Tổng cộng: 0 đ");

        try {
            List<NhanVien> employeeItems = new NhanVienDAO().findActive();
            employees.setItems(employeeItems);
            tables.setItems(dichVuBan.findAvailable());
            products.setItems(dichVuSanPham.findAvailable());
            if (!employeeItems.isEmpty()) {
                employees.setValue(employeeItems.get(0));
            }
        } catch (SQLException exception) {
            Notification.show("Không tải được dữ liệu: " + exception.getMessage());
        }

        Button addProduct = new Button("Thêm", event -> {
            SanPham product = products.getValue();
            if (product == null || quantity.getValue() == null || quantity.getValue() < 1) {
                Notification.show("Chọn sản phẩm và số lượng hợp lệ.");
                return;
            }
            ChiTietDonHang detail = new ChiTietDonHang();
            detail.setMaSanPham(product.getMaSanPham());
            detail.setTenSanPham(product.getTenSanPham());
            detail.setSoLuong(quantity.getValue());
            detail.setDonGia(product.getDonGia());
            detail.setThanhTien(product.getDonGia().multiply(
                    BigDecimal.valueOf(quantity.getValue())));
            ChiTietDonHang existing = details.stream()
                    .filter(item -> item.getMaSanPham() == product.getMaSanPham())
                    .findFirst().orElse(null);
            if (existing == null) {
                details.add(detail);
            } else {
                existing.setSoLuong(existing.getSoLuong() + quantity.getValue());
                existing.setThanhTien(existing.getDonGia().multiply(
                        BigDecimal.valueOf(existing.getSoLuong())));
            }
            detailGrid.setItems(new ArrayList<>(details));
            total.setText("Tổng cộng: " + formatMoney(details.stream()
                    .map(ChiTietDonHang::getThanhTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)));
        });

        detailGrid.addComponentColumn(detail -> new Button("Xóa", event -> {
            details.remove(detail);
            detailGrid.setItems(new ArrayList<>(details));
            total.setText("Tổng cộng: " + formatMoney(details.stream()
                    .map(ChiTietDonHang::getThanhTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)));
        })).setHeader("Thao tác");
        detailGrid.setHeight("220px");

        HorizontalLayout productRow = new HorizontalLayout(products, quantity, addProduct);
        productRow.setAlignItems(Alignment.END);
        productRow.setWidthFull();

        Button save = new Button("Tạo đơn", event -> {
            if (employees.getValue() == null || tables.getValue() == null || details.isEmpty()) {
                Notification.show("Chọn nhân viên, bàn và ít nhất một sản phẩm.");
                return;
            }
            try {
                dichVuDonHang.create(employees.getValue().getMaNhanVien(),
                        tables.getValue().getMaBan(), note.getValue(), details);
                dialog.close();
                lamMoiDanhSach();
                Notification.show("Tạo đơn hàng thành công.");
            } catch (SQLException | IllegalArgumentException exception) {
                Notification.show("Không thể tạo đơn: " + exception.getMessage());
            }
        });
        Button cancel = new Button("Hủy", event -> dialog.close());

        HorizontalLayout orderInfo = new HorizontalLayout(employees, tables);
        orderInfo.setWidthFull();
        employees.setWidthFull();
        tables.setWidthFull();
        VerticalLayout content = new VerticalLayout(
                orderInfo, productRow, detailGrid, total, note);
        content.setPadding(false);
        dialog.add(content);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void moChiTietDon(DonHang order) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Chi tiết đơn hàng #" + order.getMaDonHang());
        dialog.setWidth("650px");
        Grid<ChiTietDonHang> grid = new Grid<>(ChiTietDonHang.class, false);
        grid.addColumn(ChiTietDonHang::getTenSanPham).setHeader("Sản phẩm").setAutoWidth(true);
        grid.addColumn(ChiTietDonHang::getSoLuong).setHeader("Số lượng").setAutoWidth(true);
        grid.addColumn(detail -> formatMoney(detail.getDonGia())).setHeader("Đơn giá");
        grid.addColumn(detail -> formatMoney(detail.getThanhTien())).setHeader("Thành tiền");
        try {
            grid.setItems(dichVuDonHang.findDetails(order.getMaDonHang()));
        } catch (SQLException exception) {
            Notification.show("Không tải được chi tiết: " + exception.getMessage());
        }
        dialog.add(new H3("Tổng tiền: " + formatMoney(order.getTongTien())),
                new Span("Bàn: " + order.getTenBan()), grid);
        dialog.getFooter().add(new Button("Đóng", event -> dialog.close()));
        dialog.open();
    }

    private void moHopThoaiThanhToan(DonHang order) {
    Dialog dialog = new Dialog();
    dialog.setHeaderTitle("Thanh toán đơn #" + order.getMaDonHang());

    ComboBox<PhuongThucThanhToan> method =
            new ComboBox<>("Phương thức thanh toán");

    method.setItemLabelGenerator(PhuongThucThanhToan::getTenPhuongThuc);
    method.setWidthFull();

    // Lấy danh sách phương thức thanh toán từ MySQL
    try {
        List<PhuongThucThanhToan> methods = dichVuPhuongThuc.findAll();

        method.setItems(methods);

        if (!methods.isEmpty()) {
            method.setValue(methods.get(0));
        } else {
            Notification.show("Chưa có phương thức thanh toán nào.");
            return;
        }

    } catch (SQLException exception) {
        Notification.show("Không tải được phương thức thanh toán: "
                + exception.getMessage());
        return;
    }

    Button confirm = new Button("Xác nhận thanh toán", event -> {
        PhuongThucThanhToan selectedMethod = method.getValue();

        if (selectedMethod == null) {
            Notification.show("Vui lòng chọn phương thức thanh toán.");
            return;
        }

        try {
            dichVuDonHang.payOrder(
                    order.getMaDonHang(),
                    selectedMethod.getMaPhuongThuc()
            );

            dialog.close();
            lamMoiDanhSach();
            Notification.show("Thanh toán thành công.");

        } catch (SQLException exception) {
            Notification.show("Thanh toán thất bại: "
                    + exception.getMessage());
        }
    });

    dialog.add(
            new Span("Số tiền: " + formatMoney(order.getTongTien())),
            method
    );

    dialog.getFooter().add(
            new Button("Hủy", event -> dialog.close()),
            confirm
    );

    dialog.open();
}

    private void xoaDonHang(DonHang order) {
        Dialog dialog = new Dialog("Xóa đơn hàng #" + order.getMaDonHang() + "?");
        Button confirm = new Button("Xóa", event -> {
            try {
                dichVuDonHang.delete(order.getMaDonHang());
                dialog.close();
                lamMoiDanhSach();
            } catch (SQLException exception) {
                Notification.show("Không thể xóa: " + exception.getMessage());
            }
        });
        dialog.getFooter().add(new Button("Hủy", event -> dialog.close()), confirm);
        dialog.open();
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) return "0 đ";
        return String.format("%,.0f đ", amount);
    }
}
