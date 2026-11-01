package com.smartfood.presentation;

import com.smartfood.application.AuthenticationService;
import com.smartfood.domain.User;
import com.smartfood.exception.AuthenticationException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Arabic RTL login screen for the Smart Food Delivery application. */
public class LoginUI extends JFrame {
    private final AuthenticationService authenticationService;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginUI(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
        setTitle("سمارت فود | تسجيل الدخول");
        setSize(900, 600);
        setMinimumSize(new Dimension(780, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));
        root.setBackground(UiStyle.CREAM);

        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(UiStyle.ORANGE_DARK);
        JLabel heroImage = new JLabel(UiStyle.image("hero-food.jpg", 430, 560));
        heroImage.setHorizontalAlignment(SwingConstants.CENTER);
        hero.add(heroImage, BorderLayout.CENTER);
        root.add(hero);

        JPanel form = new JPanel();
        form.setBackground(UiStyle.CREAM);
        form.setBorder(new EmptyBorder(38, 45, 32, 45));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiStyle.rtl(form);

        JLabel logo = new JLabel("SMART FOOD");
        logo.setFont(new Font("Tahoma", Font.BOLD, 31));
        logo.setForeground(UiStyle.ORANGE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("نظام توصيل الطعام");
        subtitle.setFont(UiStyle.REGULAR); subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel welcome = new JLabel("أهلاً بعودتك!");
        welcome.setFont(new Font("Tahoma", Font.BOLD, 25)); welcome.setForeground(UiStyle.INK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel intro = new JLabel("سجّلي الدخول للمتابعة وطلب وجبتك المفضلة");
        intro.setFont(UiStyle.REGULAR); intro.setForeground(UiStyle.MUTED);
        intro.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(Box.createVerticalStrut(18)); form.add(logo); form.add(Box.createVerticalStrut(5));
        form.add(subtitle); form.add(Box.createVerticalStrut(36)); form.add(welcome);
        form.add(Box.createVerticalStrut(8)); form.add(intro); form.add(Box.createVerticalStrut(30));
        form.add(label("اسم المستخدم")); form.add(Box.createVerticalStrut(7));
        usernameField = field(); form.add(usernameField); form.add(Box.createVerticalStrut(18));
        form.add(label("كلمة المرور")); form.add(Box.createVerticalStrut(7));
        passwordField = new JPasswordField(); styleField(passwordField); form.add(passwordField);
        form.add(Box.createVerticalStrut(24));

        JButton login = UiStyle.button("تسجيل الدخول  ←", true);
        login.setAlignmentX(Component.CENTER_ALIGNMENT); login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        login.setPreferredSize(new Dimension(340, 48)); login.addActionListener(e -> performLogin());
        form.add(login); form.add(Box.createVerticalStrut(18));
        JLabel demo = new JLabel("حسابات تجريبية: customer / 1234  |  manager / 1234");
        demo.setFont(new Font("Tahoma", Font.PLAIN, 11)); demo.setForeground(UiStyle.MUTED);
        demo.setAlignmentX(Component.CENTER_ALIGNMENT); form.add(demo);
        root.add(form);
        setContentPane(root);
        getRootPane().setDefaultButton(login);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text); l.setFont(UiStyle.MEDIUM); l.setForeground(UiStyle.INK);
        l.setAlignmentX(Component.RIGHT_ALIGNMENT); return l;
    }
    private JTextField field() { JTextField f = new JTextField(); styleField(f); return f; }
    private void styleField(JTextField f) {
        f.setFont(UiStyle.REGULAR); f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        f.setPreferredSize(new Dimension(330, 42)); f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(235, 192, 161)), new EmptyBorder(7, 10, 7, 10)));
    }

    private void performLogin() {
        try {
            User user = authenticationService.login(usernameField.getText().trim(), new String(passwordField.getPassword()));
            dispose();
            RestaurantUI screen = new RestaurantUI(user);
            screen.setVisible(true);
        } catch (AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, "اسم المستخدم أو كلمة المرور غير صحيحة.", "تعذّر تسجيل الدخول", JOptionPane.ERROR_MESSAGE);
        }
    }
}
