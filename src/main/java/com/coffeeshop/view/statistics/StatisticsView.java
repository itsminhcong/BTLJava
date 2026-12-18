package com.coffeeshop.view.statistics;

import com.coffeeshop.layout.MainLayout;
import com.coffeeshop.service.DonHangService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "thong-ke", layout = MainLayout.class)
@PageTitle("Thống kê doanh thu | Quán cà phê")
public class StatisticsView extends VerticalLayout {
    private final DonHangService dichVuDonHang = new DonHangService();
    private final Span revenueCard = new Span();
    private final Span orderCard = new Span();
    private final Span averageCard = new Span();
    private final Grid<DailyRow> dailyGrid = new Grid<>(DailyRow.class, false);
    private final Grid<ProductRow> productGrid = new Grid<>(ProductRow.class, false);

    public StatisticsView() {
        setSizeFull();
        setPadding(true);

        H1 title = new H1("Thống kê doanh thu");
        DatePicker from = new DatePicker("Từ ngày");
        DatePicker to = new DatePicker("Đến ngày");
        from.setValue(LocalDate.now().withDayOfMonth(1));
        to.setValue(LocalDate.now());
        Button filter = new Button("Xem thống kê", event ->
                taiThongKe(from.getValue(), to.getValue()));

        HorizontalLayout filters = new HorizontalLayout(from, to, filter);
        filters.setAlignItems(Alignment.END);

        HorizontalLayout cards = new HorizontalLayout(
                createCard("Doanh thu", revenueCard),
                createCard("Đơn đã thanh toán", orderCard),
                createCard("Giá trị trung bình", averageCard));
        cards.setWidthFull();

        dailyGrid.addColumn(row -> row.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .setHeader("Ngày").setAutoWidth(true);
        dailyGrid.addColumn(row -> formatMoney(row.revenue)).setHeader("Doanh thu");
        dailyGrid.setAllRowsVisible(true);

        productGrid.addColumn(row -> row.name).setHeader("Sản phẩm").setAutoWidth(true);
        productGrid.addColumn(row -> row.quantity).setHeader("Số lượng").setAutoWidth(true);
        productGrid.setAllRowsVisible(true);

        HorizontalLayout tables = new HorizontalLayout(
                wrap("Doanh thu theo ngày", dailyGrid),
                wrap("Sản phẩm bán chạy", productGrid));
        tables.setWidthFull();
        tables.getChildren().forEach(component -> component.getElement().getStyle()
                .set("flex", "1"));

        add(title, filters, cards, tables);
        taiThongKe(from.getValue(), to.getValue());
    }

    private void taiThongKe(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            Notification.show("Vui lòng chọn khoảng thời gian.");
            return;
        }
        if (to.isBefore(from)) {
            Notification.show("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.");
            return;
        }
        try {
            BigDecimal revenue = dichVuDonHang.getRevenue(from, to);
            int paidOrders = dichVuDonHang.countPaidOrders(from, to);
            BigDecimal average = paidOrders == 0 ? BigDecimal.ZERO
                    : revenue.divide(BigDecimal.valueOf(paidOrders), 0, java.math.RoundingMode.HALF_UP);
            revenueCard.setText(formatMoney(revenue));
            orderCard.setText(String.valueOf(paidOrders));
            averageCard.setText(formatMoney(average));

            Map<LocalDate, BigDecimal> daily = dichVuDonHang.getDailyRevenue(from, to);
            dailyGrid.setItems(daily.entrySet().stream()
                    .map(entry -> new DailyRow(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList()));

            Map<String, Integer> products = dichVuDonHang.getTopProducts(from, to);
            productGrid.setItems(products.entrySet().stream()
                    .map(entry -> new ProductRow(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList()));
        } catch (SQLException exception) {
            Notification.show("Không thể tải thống kê: " + exception.getMessage(),
                    5000, Notification.Position.BOTTOM_END);
        }
    }

    private VerticalLayout createCard(String title, Span value) {
        Span titleSpan = new Span(title);
        titleSpan.getStyle().set("color", "#A1887F").set("font-weight", "600");
        value.getStyle().set("font-size", "26px").set("font-weight", "800")
                .set("color", "#5D4037");
        VerticalLayout card = new VerticalLayout(titleSpan, value);
        card.setPadding(true);
        card.getStyle().set("background", "white").set("border", "1px solid #E8DED2")
                .set("border-radius", "10px").set("box-sizing", "border-box");
        card.setWidth("32%");
        return card;
    }

    private VerticalLayout wrap(String title, com.vaadin.flow.component.Component table) {
        VerticalLayout layout = new VerticalLayout(new com.vaadin.flow.component.html.H3(title), table);
        layout.setPadding(true);
        layout.getStyle().set("background", "white").set("border", "1px solid #E8DED2")
                .set("border-radius", "10px").set("box-sizing", "border-box");
        return layout;
    }

    private String formatMoney(BigDecimal amount) {
        return String.format("%,.0f đ", amount);
    }

    public static class DailyRow {
        private final LocalDate date;
        private final BigDecimal revenue;
        DailyRow(LocalDate date, BigDecimal revenue) {
            this.date = date; this.revenue = revenue;
        }
        public LocalDate getDate() { return date; }
        public BigDecimal getRevenue() { return revenue; }
    }

    public static class ProductRow {
        private final String name;
        private final int quantity;
        ProductRow(String name, int quantity) { this.name = name; this.quantity = quantity; }
        public String getName() { return name; }
        public int getQuantity() { return quantity; }
    }
}
