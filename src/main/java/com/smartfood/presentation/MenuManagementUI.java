package com.smartfood.presentation;

import com.smartfood.application.RestaurantService;
import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Restaurant;
import com.smartfood.persistence.RestaurantRepository;
import com.smartfood.notification.InAppNotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Manager screen to change menu item availability and prices; changes are persisted to data/restaurants.dat. */
public class MenuManagementUI extends JFrame {
    private final Restaurant restaurant;
    private final RestaurantService service;
    private final Map<Integer, JCheckBox> availability = new LinkedHashMap<>();
    private final Map<Integer, JTextField> prices = new LinkedHashMap<>();

    public MenuManagementUI(Restaurant restaurant) {
        this.restaurant = restaurant;
        this.service = new RestaurantService(new RestaurantRepository(Path.of("data", "restaurants.dat")));
        setTitle("سمارت فود | إدارة قائمة الطعام");
        setSize(720, 560);
        setMinimumSize(new Dimension(620, 450));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiStyle.CREAM);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiStyle.ORANGE);
        header.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel title = new JLabel("إدارة قائمة الطعام  |  " + UiStyle.arabicRestaurant(restaurant.getName()));
        title.setForeground(Color.WHITE); title.setFont(UiStyle.TITLE);
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridBagLayout());
        rows.setBackground(Color.WHITE);
        rows.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(245, 211, 184)), new EmptyBorder(12, 16, 12, 16)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8); c.fill = GridBagConstraints.HORIZONTAL; c.gridy = 0;
        addHeader(rows, c, 2, "اسم الوجبة");
        addHeader(rows, c, 1, "السعر (شيكل)");
        addHeader(rows, c, 0, "متاحة للطلب؟");
        c.gridy++;
        for (MenuItem item : restaurant.getMenuItems()) {
            c.gridx = 2; c.weightx = 1;
            JLabel name = new JLabel(UiStyle.arabicItem(item.getName())); name.setFont(UiStyle.MEDIUM); rows.add(name, c);
            c.gridx = 1; c.weightx = 0.3;
            JTextField price = new JTextField(String.format(java.util.Locale.US, "%.2f", item.getPrice()), 9);
            price.setFont(UiStyle.REGULAR); prices.put(item.getId(), price); rows.add(price, c);
            c.gridx = 0; c.weightx = 0;
            JCheckBox enabled = new JCheckBox("متاحة", item.isAvailable()); enabled.setFont(UiStyle.REGULAR); enabled.setBackground(Color.WHITE);
            availability.put(item.getId(), enabled); rows.add(enabled, c);
            c.gridy++;
        }
        root.add(new JScrollPane(rows), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); bottom.setOpaque(false);
        JButton save = UiStyle.button("حفظ التغييرات ✓", true);
        save.addActionListener(e -> saveChanges());
        JButton cancel = UiStyle.button("إلغاء", false); cancel.addActionListener(e -> dispose());
        bottom.add(save); bottom.add(cancel);
        root.add(bottom, BorderLayout.SOUTH);
        UiStyle.rtl(root); setContentPane(root);
    }

    private void addHeader(JPanel panel, GridBagConstraints c, int x, String text) {
        c.gridx = x; c.weightx = x == 2 ? 1 : 0;
        JLabel label = new JLabel(text); label.setFont(UiStyle.MEDIUM); label.setForeground(UiStyle.ORANGE_DARK); panel.add(label, c);
    }

    private void saveChanges() {
        try {
            for (MenuItem item : restaurant.getMenuItems()) {
                double price = Double.parseDouble(prices.get(item.getId()).getText().trim());
                if (!Double.isFinite(price) || price < 0) throw new NumberFormatException();
                boolean saved = service.updateMenuItem(restaurant.getId(), item.getId(), availability.get(item.getId()).isSelected(), price);
                if (!saved) throw new IllegalStateException("Could not save menu item " + item.getId());
            }
            new InAppNotificationService().notifyAllCustomers("تحديث قائمة الطعام", "حدّث المدير قائمة وأسعار مطعم " + UiStyle.arabicRestaurant(restaurant.getName()) + ". افتحي المطعم للاطلاع على الأصناف والأسعار الحالية.");
            JOptionPane.showMessageDialog(this,
                    "تم حفظ قائمة الطعام. ستظهر الأصناف المتاحة فقط للعميل، وبالأسعار الجديدة.",
                    "تم الحفظ", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "يرجى إدخال سعر صحيح (صفر أو أكثر) لكل وجبة.", "سعر غير صحيح", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "تعذر حفظ التغييرات: " + ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }
}
