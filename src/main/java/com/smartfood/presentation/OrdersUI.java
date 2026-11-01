package com.smartfood.presentation;

import com.smartfood.notification.NotificationService;
import com.smartfood.notification.EmailNotificationService;
import com.smartfood.notification.CompositeNotificationService;
import com.smartfood.application.OrderLifecycleService;
import com.smartfood.application.OrderService;
import com.smartfood.domain.*;
import com.smartfood.exception.OrderValidationException;
import com.smartfood.notification.ConsoleNotificationService;
import com.smartfood.persistence.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Customer order history and manager order-lifecycle controls. */
public class OrdersUI extends JFrame {

    private final User user;
    private final OrderService orderService;
    private final OrderRepository repository;
    private final OrderStatusController statusController;
    private final NotificationService notifications;
    private Timer refreshTimer;

    private JTable table;
    private DefaultTableModel model;
    private List<Order> visibleOrders;

    private final RestaurantReviewRepository reviews =
            new RestaurantReviewRepository();

    public OrdersUI(
            User user,
            OrderService orderService,
            OrderRepository repository) {

        this.user = user;
        this.orderService = orderService;
        this.repository = repository;

        this.notifications = createNotificationService();

        this.statusController = new OrderStatusController(
                new OrderLifecycleService(notifications),
                repository
        );

        setTitle(user.getRole() == UserRole.MANAGER
                ? "سمارت فود | إدارة الطلبات"
                : "سمارت فود | طلباتي");

        setSize(1120, 650);
        setMinimumSize(new Dimension(850, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildUI();

        refreshTimer = new Timer(2000, e -> refreshRows());
        refreshTimer.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshTimer.stop();
            }
        });
    }

    private void buildUI() {

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiStyle.CREAM);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.ORANGE);
        header.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel(
                user.getRole() == UserRole.MANAGER
                        ? "إدارة الطلبات"
                        : "طلباتي وتتبع التوصيل");

        title.setFont(UiStyle.TITLE);
        title.setForeground(Color.WHITE);

        JLabel account = new JLabel(
                user.getRole() == UserRole.MANAGER
                        ? "وضع المدير"
                        : "حساب: " + user.getUsername());

        account.setFont(UiStyle.REGULAR);
        account.setForeground(Color.WHITE);

        header.add(title, BorderLayout.EAST);
        header.add(account, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        String[] cols = {
                "رقم الطلب", "المطعم", "نوع الطلب",
                "الإجمالي (شيكل)", "الحالة", "عنوان التوصيل"
        };

        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(UiStyle.REGULAR);
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(UiStyle.MEDIUM);
        table.getTableHeader().setBackground(UiStyle.PEACH);

        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);

        JButton details = UiStyle.button("عرض التفاصيل", false);
        details.addActionListener(e -> showDetails());

        JButton track = UiStyle.button("📍 تتبع الطلب", true);
        track.addActionListener(e -> trackSelected());

        JButton refresh = UiStyle.button("تحديث القائمة ↻", false);
        refresh.addActionListener(e -> refreshRows());

        actions.add(details);
        actions.add(track);
        actions.add(refresh);

        if (user.getRole() == UserRole.CUSTOMER) {

            JButton cancel = UiStyle.button("إلغاء الطلب", false);
            cancel.addActionListener(e -> cancelSelected());

            JButton received =
                    UiStyle.button("تأكيد استلام الطلب ✓", true);
            received.addActionListener(e -> confirmReceived());

            JButton review = UiStyle.button("تقييم المطعم ★", false);
            review.addActionListener(e -> reviewSelected());

            actions.add(cancel);
            actions.add(received);
            actions.add(review);

        } else {

            JButton confirm = UiStyle.button("تأكيد الطلب", true);
            confirm.addActionListener(e ->
                    updateStatus(
                            OrderStatus.CONFIRMED,
                            "تم تأكيد الطلب."));

            JButton prepare = UiStyle.button("بدء التحضير", false);
            prepare.addActionListener(e ->
                    updateStatus(
                            OrderStatus.PREPARING,
                            "تم بدء تحضير الطلب."));

            JButton ready = UiStyle.button("تجهيز الطلب", false);
            ready.addActionListener(e ->
                    updateStatus(
                            OrderStatus.READY,
                            "الطلب جاهز."));

            JButton dispatch =
                    UiStyle.button("خرج للتوصيل 🚚", true);
            dispatch.addActionListener(e ->
                    updateStatus(
                            OrderStatus.OUT_FOR_DELIVERY,
                            "خرج الطلب للتوصيل."));

            actions.add(confirm);
            actions.add(prepare);
            actions.add(ready);
            actions.add(dispatch);
        }

        root.add(actions, BorderLayout.SOUTH);

        UiStyle.rtl(root);
        setContentPane(root);

        refreshRows();
    }

    private void refreshRows() {

        model.setRowCount(0);

        visibleOrders = OrdersViewLogic.getVisibleOrders(
                repository.findAll(),
                user.getRole(),
                user.getId()
        );

        for (Order order : visibleOrders) {
            model.addRow(new Object[]{
                    order.getId(),
                    UiStyle.arabicRestaurant(
                            order.getRestaurant().getName()),
                    order.getOrderType(),
                    String.format("%.2f", order.getGrandTotal()),
                    UiStyle.arabicStatus(order.getStatus()),
                    order.getDeliveryAddress().toString()
            });
        }
    }

    private Order selectedOrder() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this, "اختاري طلباً من القائمة أولاً.");
            return null;
        }

        int id = (Integer) model.getValueAt(
                table.convertRowIndexToModel(row), 0);

        return visibleOrders.stream()
                .filter(order -> order.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private void showDetails() {

        Order order = selectedOrder();
        if (order == null) return;

        StringBuilder details = new StringBuilder()
                .append("رقم الطلب: #").append(order.getId())
                .append("\nالمطعم: ")
                .append(UiStyle.arabicRestaurant(
                        order.getRestaurant().getName()))
                .append("\nنوع الطلب: ")
                .append(order.getOrderType())
                .append("\nالمسافة المقدرة: ")
                .append(order.getDeliveryDistanceKm())
                .append(" كم")
                .append(order.getScheduledTime() == null
                        ? ""
                        : "\nوقت التوصيل المجدول: "
                                + order.getScheduledTime())
                .append("\nالعنوان: ")
                .append(order.getDeliveryAddress())
                .append("\n\nالأصناف:\n");

        for (OrderItem item : order.getItems()) {
            details.append("• ")
                    .append(UiStyle.arabicItem(
                            item.getMenuItem().getName()))
                    .append(" × ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(String.format("%.2f", item.getSubtotal()))
                    .append(" شيكل\n");
        }

        details.append("\nمجموع الطعام: ")
                .append(String.format("%.2f شيكل", order.getTotal()))
                .append("\nرسوم التوصيل: ")
                .append(String.format("%.2f شيكل", order.getDeliveryFee()))
                .append("\nالإجمالي النهائي: ")
                .append(String.format("%.2f شيكل", order.getGrandTotal()))
                .append("\nالحالة: ")
                .append(UiStyle.arabicStatus(order.getStatus()));

        JOptionPane.showMessageDialog(
                this,
                details.toString(),
                "تفاصيل الطلب",
                JOptionPane.INFORMATION_MESSAGE,
                UiStyle.image("pizza.jpg", 64, 64));
    }

    private void trackSelected() {

        Order order = selectedOrder();

        if (order != null) {
            new OrderTrackingUI(order, repository).setVisible(true);
        }
    }

    private void cancelSelected() {

        Order order = selectedOrder();
        if (order == null) return;

        if (JOptionPane.showConfirmDialog(
                this,
                "متأكدة إنك بدك تلغي الطلب #" + order.getId() + "؟",
                "تأكيد الإلغاء",
                JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            orderService.cancelOrder(order.getId());

            notifications.notifyCustomer(
                    order,
                    "تم إلغاء الطلب #" + order.getId()
                            + " بناءً على طلب العميل."
            );

            refreshRows();

            JOptionPane.showMessageDialog(
                    this, "تم إلغاء الطلب وحفظ التغيير.");

        } catch (OrderValidationException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "لا يمكن إلغاء الطلب إلا إذا كانت حالته قيد الانتظار.",
                    "تعذّر الإلغاء",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmReceived() {

        Order order = selectedOrder();
        if (order == null) return;

        if (order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            JOptionPane.showMessageDialog(
                    this,
                    "زر تأكيد الاستلام يتاح عندما تكون حالة الطلب: في الطريق.");
            return;
        }

        if (JOptionPane.showConfirmDialog(
                this,
                "هل استلمت الطلب #" + order.getId() + " فعلياً؟",
                "تأكيد الاستلام",
                JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            statusController.changeStatus(
                    order, OrderStatus.DELIVERED);

            releaseAssignedDriver(order.getId());
            refreshRows();

            JOptionPane.showMessageDialog(
                    this, "تم تسجيل استلام الطلب. شكراً إلك!");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "تعذر تأكيد الاستلام: " + ex.getMessage(),
                    "خطأ",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void releaseAssignedDriver(int orderId) {

        DriverAssignmentRepository assignments =
                new DriverAssignmentRepository();

        String driverId = assignments.findDriverId(orderId)
                .orElse(null);

        if (driverId == null) return;

        DriverRepository drivers = new DriverRepository();
        List<Driver> all = drivers.findAll();

        for (Driver driver : all) {
            if (driver.getId().equals(driverId)) {
                driver.setStatus(DriverStatus.AVAILABLE);
            }
        }

        drivers.saveAll(all);
        assignments.remove(orderId);
    }

    private void reviewSelected() {

        Order order = selectedOrder();
        if (order == null) return;

        if (user.getRole() != UserRole.CUSTOMER) return;

        RestaurantReviewUI.writeReview(
                this, user, order, reviews);
    }

    private void updateStatus(
            OrderStatus status, String message) {

        Order order = selectedOrder();
        if (order == null) return;

        try {
            System.out.println(
                    "Notification service: "
                            + notifications.getClass().getName());

            System.out.println(
                    "Changing status: "
                            + order.getStatus() + " -> " + status);

            statusController.changeStatus(order, status);
            refreshRows();

            JOptionPane.showMessageDialog(this, message);

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "تعذّر تغيير الحالة: " + ex.getMessage(),
                    "حالة غير مسموحة",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static NotificationService createNotificationService() {

        ConsoleNotificationService console =
                new ConsoleNotificationService();

        String username = System.getenv("EMAIL_USERNAME");
        String password = System.getenv("EMAIL_PASSWORD");

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {

            System.out.println(
                    "Email is not configured. Using console notifications.");

            return console;
        }

        try {
            return new CompositeNotificationService(
                    console,
                    EmailNotificationService.fromEnvironment()
            );

        } catch (Exception ex) {
            System.err.println(
                    "Email configuration error: " + ex.getMessage());

            return console;
        }
    }
}