package com.coffeeshop.view.payment;

import com.coffeeshop.model.ChiTietDonHang;
import com.coffeeshop.model.HoaDon;
import com.coffeeshop.service.DonHangService;
import com.coffeeshop.service.HoaDonService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PaymentView extends VerticalLayout {

    private final HoaDonService hoaDonService = new HoaDonService();
    private final DonHangService donHangService = new DonHangService();

    private final Grid<HoaDon> invoiceGrid =
            new Grid<>(HoaDon.class, false);

    private final TextField searchField =
            new TextField("Tìm kiếm hóa đơn");

    private final Paragraph invoiceCount = new Paragraph();

    private List<HoaDon> allInvoices = new ArrayList<>();

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PaymentView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H1 title = new H1("Quản lý hóa đơn");
        Paragraph description =
                new Paragraph("Tra cứu hóa đơn và xem chi tiết thanh toán.");

        searchField.setPlaceholder("Nhập mã hóa đơn, đơn hàng, bàn hoặc nhân viên...");
        searchField.setClearButtonVisible(true);
        searchField.setWidth("420px");
        searchField.addValueChangeListener(
                event -> filterInvoices()
        );

        Button refreshButton = new Button(
                "Làm mới",
                event -> loadInvoices()
        );
        refreshButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar =
                new HorizontalLayout(searchField, refreshButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);

        configureGrid();

        invoiceCount.setText("Tổng số hóa đơn: 0");

        add(title, description, toolbar, invoiceCount, invoiceGrid);

        loadInvoices();
    }

    // Cấu hình bảng hóa đơn
    private void configureGrid() {
        invoiceGrid.addColumn(HoaDon::getMaHoaDon)
                .setHeader("Mã hóa đơn")
                .setAutoWidth(true);

        invoiceGrid.addColumn(HoaDon::getMaDonHang)
                .setHeader("Mã đơn hàng")
                .setAutoWidth(true);

        invoiceGrid.addColumn(HoaDon::getTenBan)
                .setHeader("Bàn")
                .setAutoWidth(true);

        invoiceGrid.addColumn(HoaDon::getTenNhanVien)
                .setHeader("Nhân viên")
                .setAutoWidth(true);

        invoiceGrid.addColumn(invoice ->
                        invoice.getNgayTao() == null
                                ? ""
                                : invoice.getNgayTao().format(dateFormatter))
                .setHeader("Ngày tạo")
                .setAutoWidth(true);

        invoiceGrid.addColumn(HoaDon::getTenPhuongThuc)
                .setHeader("Phương thức thanh toán")
                .setAutoWidth(true);

        invoiceGrid.addColumn(invoice ->
                        formatMoney(invoice.getTongTien()))
                .setHeader("Tổng tiền")
                .setAutoWidth(true);

        invoiceGrid.addColumn(HoaDon::getTrangThai)
                .setHeader("Trạng thái")
                .setAutoWidth(true);

        invoiceGrid.addComponentColumn(invoice -> {
            Button detailButton = new Button(
                    "Xem chi tiết",
                    event -> openInvoiceDetail(invoice)
            );
            return detailButton;
        }).setHeader("Thao tác").setAutoWidth(true);

        invoiceGrid.setSizeFull();
    }

    // Tải danh sách hóa đơn
    private void loadInvoices() {
        try {
            allInvoices = hoaDonService.findAll();
            filterInvoices();

            invoiceCount.setText(
                    "Tổng số hóa đơn: " + allInvoices.size()
            );
        } catch (SQLException exception) {
            Notification.show(
                    "Không tải được danh sách hóa đơn: "
                            + exception.getMessage()
            );
        }
    }

    // Lọc hóa đơn theo từ khóa
    private void filterInvoices() {
        String keyword = searchField.getValue();

        if (keyword == null || keyword.trim().isEmpty()) {
            invoiceGrid.setItems(allInvoices);
            return;
        }

        String normalizedKeyword =
                keyword.trim().toLowerCase(Locale.ROOT);

        List<HoaDon> filteredInvoices = allInvoices.stream()
                .filter(invoice ->
                        contains(invoice.getMaHoaDon(), normalizedKeyword)
                        || String.valueOf(invoice.getMaDonHang())
                                .contains(normalizedKeyword)
                        || contains(invoice.getTenBan(), normalizedKeyword)
                        || contains(invoice.getTenNhanVien(), normalizedKeyword)
                )
                .toList();

        invoiceGrid.setItems(filteredInvoices);
    }

    // Kiểm tra chuỗi có chứa từ khóa
    private boolean contains(String value, String keyword) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    // Hiển thị chi tiết hóa đơn
    private void openInvoiceDetail(HoaDon invoice) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(
                "Chi tiết hóa đơn " + invoice.getMaHoaDon()
        );
        dialog.setWidth("750px");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(true);

        content.add(
                new Span("Mã hóa đơn: " + invoice.getMaHoaDon()),
                new Span("Mã đơn hàng: " + invoice.getMaDonHang()),
                new Span("Bàn: " + invoice.getTenBan()),
                new Span("Nhân viên: " + invoice.getTenNhanVien()),
                new Span("Phương thức: " + invoice.getTenPhuongThuc()),
                new Span("Trạng thái: " + invoice.getTrangThai())
        );

        if (invoice.getNgayTao() != null) {
            content.add(new Span(
                    "Ngày tạo: " + invoice.getNgayTao().format(dateFormatter)
            ));
        }

        Grid<ChiTietDonHang> detailGrid =
                new Grid<>(ChiTietDonHang.class, false);

        detailGrid.addColumn(ChiTietDonHang::getTenSanPham)
                .setHeader("Sản phẩm")
                .setAutoWidth(true);

        detailGrid.addColumn(ChiTietDonHang::getSoLuong)
                .setHeader("Số lượng")
                .setAutoWidth(true);

        detailGrid.addColumn(detail ->
                        formatMoney(detail.getDonGia()))
                .setHeader("Đơn giá")
                .setAutoWidth(true);

        detailGrid.addColumn(detail ->
                        formatMoney(detail.getThanhTien()))
                .setHeader("Thành tiền")
                .setAutoWidth(true);

        try {
            List<ChiTietDonHang> details =
                    donHangService.findDetails(invoice.getMaDonHang());

            detailGrid.setItems(details);
            detailGrid.setAllRowsVisible(true);

            content.add(
                    new H3("Danh sách sản phẩm"),
                    detailGrid,
                    new H3("Tổng tiền: " + formatMoney(invoice.getTongTien()))
            );
        } catch (SQLException exception) {
            Notification.show(
                    "Không tải được chi tiết hóa đơn: "
                            + exception.getMessage()
            );
            dialog.close();
            return;
        }

        Button closeButton = new Button(
                "Đóng",
                event -> dialog.close()
        );

        dialog.add(content);
        dialog.getFooter().add(closeButton);
        dialog.open();
    }

    // Định dạng tiền Việt Nam
    private String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }

        return String.format("%,.0f đ", amount);
    }
}
