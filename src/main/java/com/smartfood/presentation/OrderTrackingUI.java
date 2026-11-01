
package com.smartfood.presentation;

import com.smartfood.domain.*;
import com.smartfood.persistence.DriverAssignmentRepository;
import com.smartfood.persistence.DriverRepository;
import com.smartfood.persistence.OrderRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

/**
 * Customer-facing order tracking with a timestamped status timeline
 * and assigned-driver details.
 */
public final class OrderTrackingUI extends JFrame {

    private final Order order;
    private final OrderRepository orders;

    private final JTextArea timeline = new JTextArea();
    private final JLabel current = new JLabel();
    private final JLabel driver = new JLabel();

    private final javax.swing.Timer timer;

    public OrderTrackingUI(Order order, OrderRepository orders) {
        this.order = order;
        this.orders = orders;

        setTitle("تتبع الطلب #" + order.getId());
        setSize(650, 560);
        setMinimumSize(new Dimension(540, 440));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiStyle.CREAM);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new GridLayout(0, 1, 4, 4));
        header.setBackground(UiStyle.ORANGE);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("📍 تتبع الطلب #" + order.getId());
        title.setFont(UiStyle.TITLE);
        title.setForeground(Color.WHITE);

        current.setFont(UiStyle.MEDIUM);
        current.setForeground(Color.WHITE);

        driver.setFont(UiStyle.REGULAR);
        driver.setForeground(Color.WHITE);

        header.add(title);
        header.add(current);
        header.add(driver);

        root.add(header, BorderLayout.NORTH);

        timeline.setEditable(false);
        timeline.setFont(new Font("Tahoma", Font.PLAIN, 14));
        timeline.setMargin(new Insets(12, 12, 12, 12));

        root.add(new JScrollPane(timeline), BorderLayout.CENTER);

        JLabel note = new JLabel(
            "التتبع يعرض مراحل الطلب المسجلة داخل النظام، وليس GPS مباشرًا."
        );
        note.setFont(UiStyle.REGULAR);
        note.setForeground(UiStyle.MUTED);

        root.add(note, BorderLayout.SOUTH);

        UiStyle.rtl(root);
        setContentPane(root);

        refresh();

        timer = new javax.swing.Timer(2500, e -> refresh());
        timer.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                timer.stop();
            }
        });
    }

    private void refresh() {
        Order latest = orders.findById(order.getId()).orElse(order);

        current.setText(
            "الحالة الحالية: " + UiStyle.arabicStatus(latest.getStatus())
        );

        driver.setText("السائق: " + driverDetails());

        timeline.setText(
            OrderTrackingFormatter.formatTimeline(latest)
        );

        timeline.setCaretPosition(0);
    }

    private String driverDetails() {
        Optional<String> id =
            new DriverAssignmentRepository().findDriverId(order.getId());

        if (id.isEmpty()) {
            return "لم يتم إسناد سائق بعد";
        }

        return new DriverRepository()
            .findAll()
            .stream()
            .filter(d -> d.getId().equals(id.get()))
            .findFirst()
            .map(d -> d.getName() + " (" + d.getType() + ")")
            .orElse("تم إسناد سائق رقم " + id.get());
    }
}
