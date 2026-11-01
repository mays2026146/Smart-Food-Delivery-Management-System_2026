package com.smartfood.presentation;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/** Shared visual settings and bundled image helpers for the Arabic UI. */
final class UiStyle {
    static final Color ORANGE = new Color(245, 91, 18);
    static final Color ORANGE_DARK = new Color(202, 65, 8);
    static final Color CREAM = new Color(255, 247, 239);
    static final Color PEACH = new Color(255, 235, 216);
    static final Color INK = new Color(43, 37, 33);
    static final Color MUTED = new Color(119, 109, 101);
    static final Color GREEN = new Color(35, 145, 82);
    static final Font REGULAR = new Font("Tahoma", Font.PLAIN, 13);
    static final Font MEDIUM = new Font("Tahoma", Font.BOLD, 14);
    static final Font TITLE = new Font("Tahoma", Font.BOLD, 25);

    private UiStyle() {}

    static void rtl(Component component) {
        component.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    static JButton button(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(MEDIUM);
        b.setBackground(primary ? ORANGE : Color.WHITE);
        b.setForeground(primary ? Color.WHITE : ORANGE_DARK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ORANGE : new Color(245, 190, 157)),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static ImageIcon image(String name, int width, int height) {
        URL url = UiStyle.class.getResource("/images/" + name);
        if (url == null) return placeholder(width, height, name.startsWith("burger") ? "🍔" : "🍕");
        Image img = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private static ImageIcon placeholder(int width, int height, String emoji) {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(PEACH); g.fillRect(0, 0, width, height);
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(22, height / 2)));
        g.setColor(ORANGE); g.drawString(emoji, width / 3, height * 2 / 3);
        g.dispose();
        return new ImageIcon(image);
    }

    static String arabicItem(String name) {
        return switch (name) {
            case "Margherita Pizza" -> "بيتزا مارغريتا";
            case "Pepperoni Pizza" -> "بيتزا بيبروني";
            case "Mushroom Pizza" -> "بيتزا بالفطر";
            case "Classic Burger" -> "برغر كلاسيك";
            case "Cheese Burger" -> "برغر بالجبنة";
            case "Chicken Meal" -> "وجبة دجاج";
            default -> name;
        };
    }

    static String arabicRestaurant(String name) {
        return switch (name) {
            case "Pizza House" -> "بيتزا هاوس";
            case "Burger Station" -> "برغر ستيشن";
            case "Late Night Kitchen" -> "مطبخ آخر الليل";
            default -> name;
        };
    }

    static String arabicStatus(com.smartfood.domain.OrderStatus status) {
        return switch (status) {
            case PENDING -> "قيد الانتظار";
            case CONFIRMED -> "تم التأكيد";
            case PREPARING -> "قيد التحضير";
            case READY -> "جاهز";
            case OUT_FOR_DELIVERY -> "في الطريق";
            case DELIVERED -> "تم التوصيل";
            case CANCELLED -> "ملغي";
        };
    }
}
