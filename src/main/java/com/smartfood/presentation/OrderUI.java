package com.smartfood.presentation;

import com.smartfood.application.OrderService;
import com.smartfood.domain.DeliveryAddress;
import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderType;
import com.smartfood.domain.DeliveryPricingConfig;
import com.smartfood.domain.OrderTypeRules;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.User;
import com.smartfood.exception.OrderValidationException;
import com.smartfood.persistence.OrderRepository;
import com.smartfood.notification.InAppNotificationService;
import com.smartfood.notification.EmailNotificationService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Arabic order creation screen with live total and delivery validation. */
public class OrderUI extends JFrame {
    private final User customer;
    private final Restaurant restaurant;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final Map<MenuItem, JSpinner> quantityFields = new LinkedHashMap<>();
    private final JComboBox<String> cityField = new JComboBox<>(new String[]{"نابلس", "رام الله", "القدس", "الخليل", "جنين"});
    private final JTextField streetField = new JTextField();
    private final JLabel totalLabel = new JLabel();
    private final JComboBox<OrderType> orderTypeField = new JComboBox<>(OrderType.values());
    private final JTextField scheduledField = new JTextField(LocalDateTime.now().plusHours(2).withSecond(0).withNano(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    private final DeliveryPricingConfig pricingConfig = DeliveryPricingConfig.load();
    private final JSpinner distanceField = new JSpinner(new SpinnerNumberModel(5.0, 0.0, 200.0, 0.5));

    public OrderUI(User customer, Restaurant restaurant, OrderService orderService, OrderRepository orderRepository) {
        this.customer = customer; this.restaurant = restaurant; this.orderService = orderService; this.orderRepository = orderRepository;
        setTitle("سمارت فود | تقديم طلب"); setSize(1000, 720); setMinimumSize(new Dimension(820, 620));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); setLocationRelativeTo(null); buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(UiStyle.CREAM);
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(UiStyle.ORANGE); header.setBorder(new EmptyBorder(18, 25, 18, 25));
        JLabel title = new JLabel("تقديم طلبك"); title.setFont(UiStyle.TITLE); title.setForeground(Color.WHITE);
        JLabel rest = new JLabel(UiStyle.arabicRestaurant(restaurant.getName()) + "   🍴"); rest.setFont(UiStyle.MEDIUM); rest.setForeground(Color.WHITE);
        header.add(title, BorderLayout.EAST); header.add(rest, BorderLayout.WEST); root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16)); content.setBackground(UiStyle.CREAM); content.setBorder(new EmptyBorder(18, 24, 20, 24));
        JPanel heading = new JPanel(new BorderLayout()); heading.setOpaque(false);
        JLabel menuTitle = new JLabel("قائمة الطعام"); menuTitle.setFont(new Font("Tahoma", Font.BOLD, 20)); menuTitle.setForeground(UiStyle.INK);
        JLabel hint = new JLabel("حددي الكمية لكل صنف، والمجموع يتحدث تلقائياً"); hint.setFont(UiStyle.REGULAR); hint.setForeground(UiStyle.MUTED);
        heading.add(menuTitle, BorderLayout.EAST); heading.add(hint, BorderLayout.WEST);
        JPanel center = new JPanel(new BorderLayout(0, 10)); center.setOpaque(false); center.add(heading, BorderLayout.NORTH);

        JPanel list = new JPanel(); list.setBackground(Color.WHITE); list.setBorder(BorderFactory.createLineBorder(new Color(245, 211, 184))); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (MenuItem item : restaurant.getMenuItems()) {
            if (!item.isAvailable()) continue;
            list.add(itemRow(item)); list.add(new JSeparator());
        }
        JScrollPane scroll = new JScrollPane(list); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(16); center.add(scroll, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(); bottom.setOpaque(false); bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JPanel addressBox = new JPanel(new GridBagLayout()); addressBox.setBackground(Color.WHITE); addressBox.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(245, 211, 184)), new EmptyBorder(12, 14, 12, 14)));
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(5, 8, 5, 8); c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx=3; c.gridy=0; c.weightx=0; addressBox.add(label("معلومات التوصيل"), c);
        c.gridx=2; c.gridy=1; addressBox.add(label("المدينة"), c); c.gridx=1; c.weightx=0.6; cityField.setFont(UiStyle.REGULAR); addressBox.add(cityField,c);
        c.gridx=0; c.weightx=0; addressBox.add(label("عنوان الشارع"),c); c.gridx= -1;
        c.gridx=0; c.gridy=2; c.gridwidth=4; c.weightx=1; streetField.setFont(UiStyle.REGULAR); streetField.setPreferredSize(new Dimension(250, 36)); streetField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(235,192,161)), new EmptyBorder(5,8,5,8))); addressBox.add(streetField,c);
        bottom.add(addressBox); bottom.add(Box.createVerticalStrut(8));
        JPanel deliveryTypeBox = new JPanel(new GridBagLayout()); deliveryTypeBox.setBackground(Color.WHITE);
        deliveryTypeBox.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(245,211,184)), new EmptyBorder(8,12,8,12)));
        GridBagConstraints dt = new GridBagConstraints(); dt.insets=new Insets(4,7,4,7); dt.fill=GridBagConstraints.HORIZONTAL;
        dt.gridx=3;dt.gridy=0;deliveryTypeBox.add(label("نوع الطلب"),dt);dt.gridx=2;orderTypeField.setFont(UiStyle.REGULAR);deliveryTypeBox.add(orderTypeField,dt);
        dt.gridx=1;deliveryTypeBox.add(label("وقت مجدول (yyyy-MM-dd HH:mm)"),dt);dt.gridx=0;scheduledField.setFont(UiStyle.REGULAR);scheduledField.setPreferredSize(new Dimension(160,30));deliveryTypeBox.add(scheduledField,dt);
        dt.gridx=3;dt.gridy=1;deliveryTypeBox.add(label("مسافة التوصيل التقديرية (كم)"),dt);dt.gridx=2;distanceField.setFont(UiStyle.REGULAR);deliveryTypeBox.add(distanceField,dt);
        JLabel typeHint=label("Standard عادي | Express مستعجل برسوم إضافية | Scheduled بوقت مستقبلي");dt.gridx=0;dt.gridy=1;dt.gridwidth=2;deliveryTypeBox.add(typeHint,dt);
        orderTypeField.addActionListener(e->{scheduledField.setEnabled(orderTypeField.getSelectedItem()==OrderType.SCHEDULED);updateTotal();});
        distanceField.addChangeListener(e->updateTotal()); scheduledField.setEnabled(false);
        bottom.add(deliveryTypeBox); bottom.add(Box.createVerticalStrut(10));

        JPanel actionRow = new JPanel(new BorderLayout(12, 0)); actionRow.setOpaque(false);
        totalLabel.setFont(new Font("Tahoma", Font.BOLD, 20)); totalLabel.setForeground(UiStyle.ORANGE_DARK);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); buttons.setOpaque(false);
        JButton history = UiStyle.button("طلباتي", false); history.addActionListener(e -> new OrdersUI(customer, orderService, orderRepository).setVisible(true));
        JButton place = UiStyle.button("تأكيد الطلب  ✓", true); place.addActionListener(e -> placeOrder());
        buttons.add(history); buttons.add(place); actionRow.add(totalLabel, BorderLayout.EAST); actionRow.add(buttons, BorderLayout.WEST);
        bottom.add(actionRow); content.add(bottom, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER); UiStyle.rtl(root); setContentPane(root); updateTotal();
    }

    private JPanel itemRow(MenuItem item) {
        JPanel row = new JPanel(new BorderLayout(14, 0)); row.setBackground(Color.WHITE); row.setBorder(new EmptyBorder(12, 14, 12, 14)); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        String image = item.getName().contains("Burger") ? "burger.jpg" : item.getName().contains("Mushroom") ? "pasta.jpg" : item.getName().contains("Pepperoni") ? "pepperoni.jpg" : "pizza.jpg";
        JLabel photo = new JLabel(UiStyle.image(image, 105, 85)); photo.setPreferredSize(new Dimension(105,85)); row.add(photo, BorderLayout.WEST);
        JPanel detail = new JPanel(); detail.setOpaque(false); detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(UiStyle.arabicItem(item.getName())); name.setFont(new Font("Tahoma", Font.BOLD, 16)); name.setForeground(UiStyle.INK);
        JLabel description = new JLabel(description(item)); description.setFont(new Font("Tahoma", Font.PLAIN, 11)); description.setForeground(UiStyle.MUTED);
        JLabel price = new JLabel(String.format("%.2f شيكل", item.getPrice())); price.setFont(UiStyle.MEDIUM); price.setForeground(UiStyle.ORANGE_DARK);
        detail.add(name); detail.add(Box.createVerticalStrut(5)); detail.add(description); detail.add(Box.createVerticalStrut(6)); detail.add(price); row.add(detail, BorderLayout.CENTER);
        JPanel quantityPanel = new JPanel(); quantityPanel.setOpaque(false); quantityPanel.setLayout(new BoxLayout(quantityPanel, BoxLayout.Y_AXIS));
        JLabel qLabel = new JLabel("الكمية"); qLabel.setFont(UiStyle.REGULAR); qLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1)); spinner.setFont(UiStyle.MEDIUM); spinner.setPreferredSize(new Dimension(78, 34)); spinner.setMaximumSize(new Dimension(78, 34));
        spinner.addChangeListener(e -> updateTotal()); quantityFields.put(item, spinner);
        quantityPanel.add(qLabel); quantityPanel.add(Box.createVerticalStrut(7)); quantityPanel.add(spinner); row.add(quantityPanel, BorderLayout.EAST);
        return row;
    }

    private String description(MenuItem item) {
        if (item.getName().contains("Burger")) return "برغر طازج مع إضافات مميزة";
        if (item.getName().contains("Pepperoni")) return "بيتزا مع شرائح البيبروني والجبنة";
        if (item.getName().contains("Mushroom")) return "بيتزا بالفطر والجبنة";
        return "بيتزا إيطالية مع الموزاريلا والريحان الطازج";
    }

    private JLabel label(String text) { JLabel l = new JLabel(text); l.setFont(UiStyle.MEDIUM); l.setForeground(UiStyle.INK); return l; }

    private Map<MenuItem, Integer> selectedItems() {
        Map<MenuItem, Integer> selected = new LinkedHashMap<>();
        for (Map.Entry<MenuItem, JSpinner> e : quantityFields.entrySet()) { int q=(Integer)e.getValue().getValue(); if(q>0) selected.put(e.getKey(),q); }
        return selected;
    }
    private void updateTotal() {
        double total=0; for (Map.Entry<MenuItem,JSpinner> e:quantityFields.entrySet()) total += e.getKey().getPrice()*(Integer)e.getValue().getValue();
        OrderType selectedType=(OrderType)orderTypeField.getSelectedItem();
        double fee=pricingConfig.calculateFee(selectedType,(Double)distanceField.getValue());
        totalLabel.setText(String.format("الطعام: %.2f + التوصيل: %.2f = %.2f شيكل | الحد الأدنى للطعام: %.2f", total, fee, total+fee, restaurant.getMinimumOrderValue()));
    }
    private void placeOrder() {
        String city = switch (String.valueOf(cityField.getSelectedItem())) { case "نابلس" -> "Nablus"; case "رام الله" -> "Ramallah"; case "القدس" -> "Jerusalem"; case "الخليل" -> "Hebron"; case "جنين" -> "Jenin"; default -> ""; };
        DeliveryAddress address = new DeliveryAddress(city, streetField.getText().trim());
        try {
            OrderType selectedType=(OrderType)orderTypeField.getSelectedItem();
            LocalDateTime scheduled=null;
            if(selectedType==OrderType.SCHEDULED){try{scheduled=LocalDateTime.parse(scheduledField.getText().trim(),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));}catch(Exception invalid){throw new IllegalArgumentException("اكتبي وقتاً بالصيغة yyyy-MM-dd HH:mm");}}
            OrderTypeRules.validate(selectedType,scheduled);
            double fee=pricingConfig.calculateFee(selectedType,(Double)distanceField.getValue());
            Order order = orderService.placeOrder(customer, restaurant, selectedItems(), address, selectedType, scheduled, fee, (Double)distanceField.getValue());
         // Notify manager when a new order is created
            try {
                EmailNotificationService.fromEnvironment().notifyManager(
                    "تم استلام طلب جديد!\n"
                    + "رقم الطلب: #" + order.getId() + "\n"
                    + "المطعم: " + restaurant.getName() + "\n"
                    + "الإجمالي: " + String.format("%.2f شيكل", order.getGrandTotal()) + "\n"
                    + "نوع الطلب: " + order.getOrderType()
                );
            } catch (Exception ex) {
                System.err.println("Failed to notify manager about new order: " + ex.getMessage());
            }
            new InAppNotificationService().notifyOrderCustomer(order, "تم استلام طلبك", "تم تسجيل طلبك بنجاح. نوع الطلب: " + order.getOrderType() + "، والحالة الحالية: " + order.getStatus() + ".");
            StringBuilder items = new StringBuilder();
            order.getItems().forEach(i -> items.append("• ").append(UiStyle.arabicItem(i.getMenuItem().getName())).append(" × ").append(i.getQuantity()).append("\n"));
            JOptionPane.showMessageDialog(this, "تم تقديم طلبك بنجاح!\n\nرقم الطلب: #" + order.getId() + "\n" + items + "\nنوع الطلب: " + order.getOrderType() + (order.getScheduledTime()==null?"":"\nوقت التوصيل: "+order.getScheduledTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))) + "\nرسوم التوصيل: " + String.format("%.2f شيكل",order.getDeliveryFee()) + "\nالإجمالي: " + String.format("%.2f شيكل", order.getGrandTotal()) + "\nالحالة: " + UiStyle.arabicStatus(order.getStatus()), "تم تأكيد الطلب", JOptionPane.INFORMATION_MESSAGE, UiStyle.image("pizza.jpg", 64, 64));
            quantityFields.values().forEach(s -> s.setValue(0)); streetField.setText(""); updateTotal();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "بيانات الطلب غير صحيحة", JOptionPane.ERROR_MESSAGE);
        } catch (OrderValidationException ex) {
            JOptionPane.showMessageDialog(this, arabicError(ex.getMessage()), "تعذّر تقديم الطلب", JOptionPane.ERROR_MESSAGE);
        }
    }
    private String arabicError(String message) {
        if (message.contains("cannot be empty")) return "لا يمكن تقديم طلب فارغ. اختاري صنفاً واحداً على الأقل.";
        if (message.contains("Quantity")) return "الكمية غير صحيحة. يجب أن تكون أكبر من صفر.";
        if (message.contains("Unavailable")) return "أحد الأصناف غير متوفر حالياً.";
        if (message.contains("minimum order")) return "قيمة الطلب أقل من الحد الأدنى للمطعم.";
        if (message.contains("delivery address")) return "يرجى إدخال عنوان توصيل صحيح.";
        if (message.contains("delivery zone")) return "عذراً، المطعم لا يوصل إلى المنطقة المحددة.";
        if (message.contains("closed")) return "المطعم مغلق حالياً.";
        return "تعذّر تقديم الطلب: " + message;
    }
}
