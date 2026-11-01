package com.smartfood.presentation;

import com.smartfood.domain.User;
import com.smartfood.notification.InAppNotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Customer-facing notification inbox with persistent read/unread state. */
public class CustomerNotificationsUI extends JFrame {
    private final User customer;
    private final InAppNotificationService notifications = new InAppNotificationService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"الحالة", "التاريخ والوقت", "العنوان", "التفاصيل", "رقم الطلب"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();
    private javax.swing.Timer refreshTimer;

    public CustomerNotificationsUI(User customer) {
        if (customer == null) throw new IllegalArgumentException("حساب العميل مطلوب");
        this.customer = customer;
        setTitle("سمارت فود | إشعارات العميل");
        setSize(900, 540); setMinimumSize(new Dimension(720, 420));
        setLocationRelativeTo(null); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildUI(); refreshRows();
        refreshTimer = new javax.swing.Timer(2500, e -> refreshRows());
        refreshTimer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent event) { refreshTimer.stop(); }
        });
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiStyle.CREAM); root.setBorder(new EmptyBorder(20, 22, 20, 22));
        JPanel header = new JPanel(new BorderLayout(8, 8)); header.setBackground(UiStyle.ORANGE);
        header.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel title = new JLabel("🔔 إشعاراتي"); title.setFont(UiStyle.TITLE); title.setForeground(Color.WHITE);
        JLabel username = new JLabel("الحساب: " + customer.getUsername()); username.setFont(UiStyle.REGULAR); username.setForeground(Color.WHITE);
        header.add(title, BorderLayout.EAST); header.add(username, BorderLayout.WEST); root.add(header, BorderLayout.NORTH);

        table.setFont(UiStyle.REGULAR); table.setRowHeight(34); table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(UiStyle.MEDIUM); table.getTableHeader().setBackground(UiStyle.PEACH);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(135);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(390);
        table.getColumnModel().getColumn(4).setPreferredWidth(75);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 0)); footer.setOpaque(false);
        summary.setFont(UiStyle.MEDIUM); summary.setForeground(UiStyle.INK);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); actions.setOpaque(false);
        JButton readAll = UiStyle.button("تحديد الكل كمقروء ✓", true);
        readAll.addActionListener(e -> { notifications.markAllRead(customer.getUsername()); refreshRows(); });
        JButton refresh = UiStyle.button("تحديث ↻", false); refresh.addActionListener(e -> refreshRows());
        actions.add(readAll); actions.add(refresh); footer.add(summary, BorderLayout.EAST); footer.add(actions, BorderLayout.WEST);
        root.add(footer, BorderLayout.SOUTH); UiStyle.rtl(root); setContentPane(root);
    }

    private void refreshRows() {
        model.setRowCount(0);
        for (InAppNotificationService.Entry entry : notifications.getForCustomer(customer.getUsername())) {
            model.addRow(new Object[]{entry.isRead() ? "مقروء" : "جديد ●", entry.getTimestamp(), entry.getTitle(), entry.getMessage(), entry.getOrderId() == 0 ? "—" : "#" + entry.getOrderId()});
        }
        int unread = notifications.unreadCount(customer.getUsername());
        summary.setText("عدد الإشعارات: " + model.getRowCount() + " | غير المقروءة: " + unread);
    }
}
