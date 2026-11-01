package com.smartfood.presentation;

import com.smartfood.application.OrderService;
import com.smartfood.application.RestaurantService;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import com.smartfood.persistence.OrderRepository;
import com.smartfood.persistence.RestaurantRepository;
import com.smartfood.persistence.RestaurantReviewRepository;
import com.smartfood.notification.InAppNotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.List;

/** Arabic restaurant catalogue screen. */
public class RestaurantUI extends JFrame {
    private final RestaurantService restaurantService;
    private final User customer;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public RestaurantUI() { this(new User(1, "customer", "1234", UserRole.CUSTOMER)); }

    public RestaurantUI(User customer) {
        this.customer = customer;
        RestaurantRepository restaurantRepository = new RestaurantRepository(Path.of("data", "restaurants.dat"));
        restaurantService = new RestaurantService(restaurantRepository);
        orderRepository = new OrderRepository(Path.of("data", "orders.dat"));
        orderService = new OrderService(orderRepository);
        setTitle("سمارت فود | المطاعم");
        setSize(1050, 720); setMinimumSize(new Dimension(850, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()); root.setBackground(UiStyle.CREAM);
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(UiStyle.ORANGE); header.setBorder(new EmptyBorder(20, 28, 20, 28));
        JLabel brand = new JLabel("🍴  SMART FOOD  |  نظام توصيل الطعام");
        brand.setFont(new Font("Tahoma", Font.BOLD, 22)); brand.setForeground(Color.WHITE);
        JLabel account = new JLabel((customer.getRole() == UserRole.MANAGER ? "مدير النظام" : "مرحباً، " + customer.getUsername()) + "   ◉");
        account.setFont(UiStyle.MEDIUM); account.setForeground(Color.WHITE);
        header.add(brand, BorderLayout.WEST); header.add(account, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16)); body.setBackground(UiStyle.CREAM);
        body.setBorder(new EmptyBorder(25, 32, 25, 32));
        JPanel titlePanel = new JPanel(new BorderLayout()); titlePanel.setOpaque(false);
        JLabel title = new JLabel("المطاعم المتاحة"); title.setFont(UiStyle.TITLE); title.setForeground(UiStyle.INK);
        JLabel subtitle = new JLabel("اختاري مطعمك المفضل واطلبي وجبتك بسهولة"); subtitle.setFont(UiStyle.REGULAR); subtitle.setForeground(UiStyle.MUTED);
        JPanel titleStack = new JPanel(); titleStack.setOpaque(false); titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(title); titleStack.add(Box.createVerticalStrut(5)); titleStack.add(subtitle);
        JButton orders = UiStyle.button(customer.getRole() == UserRole.MANAGER ? "إدارة الطلبات" : "طلباتي  ☰", false);
        orders.addActionListener(e -> new OrdersUI(customer, orderService, orderRepository).setVisible(true));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); actions.setOpaque(false);
        actions.add(orders);
        if (customer.getRole() == UserRole.CUSTOMER) {
            InAppNotificationService notificationService = new InAppNotificationService();
            JButton notifications = UiStyle.button("🔔 الإشعارات (" + notificationService.unreadCount(customer.getUsername()) + ")", true);
            notifications.addActionListener(e -> {
                CustomerNotificationsUI inbox = new CustomerNotificationsUI(customer);
                inbox.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override public void windowClosed(java.awt.event.WindowEvent event) {
                        notifications.setText("🔔 الإشعارات (" + notificationService.unreadCount(customer.getUsername()) + ")");
                    }
                });
                inbox.setVisible(true);
            });
            actions.add(notifications);
            javax.swing.Timer notificationCounterTimer = new javax.swing.Timer(2500, e ->
                    notifications.setText("🔔 الإشعارات (" + notificationService.unreadCount(customer.getUsername()) + ")"));
            notificationCounterTimer.start();
            addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosed(java.awt.event.WindowEvent event) { notificationCounterTimer.stop(); }
            });
        }
        if (customer.getRole() == UserRole.MANAGER) {
            JButton operations = UiStyle.button("لوحة المدير والعمليات ⚙", true);
            operations.addActionListener(e -> new OperationsUI(customer).setVisible(true));
            actions.add(operations);
        }
        titlePanel.add(titleStack, BorderLayout.EAST); titlePanel.add(actions, BorderLayout.WEST);
        body.add(titlePanel, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(0, 2, 18, 18)); cards.setBackground(UiStyle.CREAM);
        List<Restaurant> restaurants = customer.getRole() == UserRole.MANAGER
                ? restaurantService.getAllRestaurants()
                : restaurantService.getAvailableRestaurants();
        for (Restaurant restaurant : restaurants) cards.add(createCard(restaurant));
        JScrollPane scroll = new JScrollPane(cards); scroll.setBorder(null); scroll.getVerticalScrollBar().setUnitIncrement(18);
        body.add(scroll, BorderLayout.CENTER);
        JLabel footer = new JLabel("  طازج، سريع، وبوصلك لعندك ♥"); footer.setFont(UiStyle.REGULAR); footer.setForeground(UiStyle.MUTED);
        body.add(footer, BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER); UiStyle.rtl(root); setContentPane(root);
    }

    private JPanel createCard(Restaurant restaurant) {
        JPanel card = new JPanel(new BorderLayout(14, 0)); card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(245, 211, 184)), new EmptyBorder(14, 14, 14, 14)));
        card.setPreferredSize(new Dimension(420, 315));
        String image = restaurant.getName().contains("Burger") ? "burger.jpg" : "pizza-house.jpg";
        JLabel photo = new JLabel(UiStyle.image(image, 155, 155)); photo.setPreferredSize(new Dimension(155, 155));
        card.add(photo, BorderLayout.WEST);
        JPanel info = new JPanel(); info.setOpaque(false); info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(UiStyle.arabicRestaurant(restaurant.getName())); name.setFont(new Font("Tahoma", Font.BOLD, 20)); name.setForeground(UiStyle.ORANGE_DARK);
        JLabel status = new JLabel(restaurant.isOpen() ? "● مفتوح الآن" : "● مغلق حالياً");
        status.setFont(UiStyle.MEDIUM);
        status.setForeground(restaurant.isOpen() ? UiStyle.GREEN : new Color(180, 55, 45));
        JLabel count = new JLabel(restaurant.getAvailableMenuItems().size() + " أصناف متاحة"); count.setFont(UiStyle.REGULAR); count.setForeground(UiStyle.MUTED);
        RestaurantReviewRepository reviewRepository = new RestaurantReviewRepository();
        int reviewCount = reviewRepository.countForRestaurant(restaurant.getId());
        JLabel rating = new JLabel(reviewCount == 0 ? "★ لا توجد تقييمات بعد" : String.format("★ %.1f/5 (%d تقييم)", reviewRepository.averageRating(restaurant.getId()), reviewCount));
        rating.setFont(UiStyle.MEDIUM); rating.setForeground(UiStyle.ORANGE_DARK);
        JLabel zone = new JLabel("التوصيل: " + (restaurant.getDeliveryZone().equalsIgnoreCase("Nablus") ? "نابلس" : restaurant.getDeliveryZone())); zone.setFont(UiStyle.REGULAR); zone.setForeground(UiStyle.MUTED);
        JLabel minimum = new JLabel(String.format("الحد الأدنى: %.2f شيكل", restaurant.getMinimumOrderValue())); minimum.setFont(UiStyle.REGULAR); minimum.setForeground(UiStyle.MUTED);
        JButton view = UiStyle.button("عرض القائمة  ←", true); view.setAlignmentX(Component.RIGHT_ALIGNMENT);
        view.setEnabled(restaurant.isOpen());
       
        view.addActionListener(e ->
        new OrderUI(customer, restaurant, orderService, orderRepository).setVisible(true)
    );
        info.add(name); info.add(Box.createVerticalStrut(9)); info.add(status); info.add(Box.createVerticalStrut(7));
        info.add(count); info.add(Box.createVerticalStrut(4)); info.add(rating); info.add(Box.createVerticalStrut(4)); info.add(zone); info.add(Box.createVerticalStrut(4)); info.add(minimum);
        info.add(Box.createVerticalStrut(12));
        if (customer.getRole() == UserRole.MANAGER) {
            JButton menuManagement = UiStyle.button("إدارة الوجبات والأسعار", false);
            menuManagement.setAlignmentX(Component.RIGHT_ALIGNMENT);
            menuManagement.addActionListener(e -> {
                MenuManagementUI menuUI = new MenuManagementUI(restaurant);
                menuUI.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override public void windowClosed(java.awt.event.WindowEvent event) {
                        new RestaurantUI(customer).setVisible(true);
                    }
                });
                menuUI.setVisible(true);
                dispose();
            });
            info.add(menuManagement);
            info.add(Box.createVerticalStrut(8));
            JButton toggle = UiStyle.button(restaurant.isOpen() ? "إغلاق المطعم" : "فتح المطعم", !restaurant.isOpen());
            toggle.setAlignmentX(Component.RIGHT_ALIGNMENT);
            toggle.addActionListener(e -> {
                boolean newState = !restaurant.isOpen();
                boolean saved = restaurantService.setRestaurantOpen(restaurant.getId(), newState);
                if (saved) {
                    JOptionPane.showMessageDialog(this,
                            newState ? "تم فتح المطعم، وسيظهر الآن للعملاء." : "تم إغلاق المطعم، ولن يظهر للعملاء.",
                            "تم تحديث حالة المطعم", JOptionPane.INFORMATION_MESSAGE);
                    new InAppNotificationService().notifyAllCustomers("تحديث المطعم", "تم " + (newState ? "فتح" : "إغلاق") + " مطعم " + UiStyle.arabicRestaurant(restaurant.getName()) + " من إدارة النظام.");
                    buildUI();
                    revalidate();
                    repaint();
                }
            });
            info.add(toggle);
            info.add(Box.createVerticalStrut(8));
        }
        JButton showReviews = UiStyle.button("عرض التقييمات ★", false);
        showReviews.setAlignmentX(Component.RIGHT_ALIGNMENT);
        showReviews.addActionListener(e -> RestaurantReviewUI.showReviews(this, restaurant, reviewRepository));
        info.add(showReviews); info.add(Box.createVerticalStrut(7));
        info.add(view); card.add(info, BorderLayout.CENTER);
        return card;
    }
}
