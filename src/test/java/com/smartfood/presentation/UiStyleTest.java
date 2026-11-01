
package com.smartfood.presentation;

import com.smartfood.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class UiStyleTest {

    @Test
    void arabicItemShouldTranslateKnownItems() {
        assertEquals("بيتزا مارغريتا",
                UiStyle.arabicItem("Margherita Pizza"));
        assertEquals("بيتزا بيبروني",
                UiStyle.arabicItem("Pepperoni Pizza"));
        assertEquals("بيتزا بالفطر",
                UiStyle.arabicItem("Mushroom Pizza"));
        assertEquals("برغر كلاسيك",
                UiStyle.arabicItem("Classic Burger"));
        assertEquals("برغر بالجبنة",
                UiStyle.arabicItem("Cheese Burger"));
        assertEquals("وجبة دجاج",
                UiStyle.arabicItem("Chicken Meal"));
    }

    @Test
    void arabicItemShouldKeepUnknownName() {
        assertEquals("Unknown Meal",
                UiStyle.arabicItem("Unknown Meal"));
    }

    @Test
    void arabicRestaurantShouldTranslateKnownRestaurants() {
        assertEquals("بيتزا هاوس",
                UiStyle.arabicRestaurant("Pizza House"));
        assertEquals("برغر ستيشن",
                UiStyle.arabicRestaurant("Burger Station"));
        assertEquals("مطبخ آخر الليل",
                UiStyle.arabicRestaurant("Late Night Kitchen"));
    }

    @Test
    void arabicRestaurantShouldKeepUnknownName() {
        assertEquals("My Restaurant",
                UiStyle.arabicRestaurant("My Restaurant"));
    }

    @Test
    void arabicStatusShouldTranslateEveryStatus() {
        assertEquals("قيد الانتظار",
                UiStyle.arabicStatus(OrderStatus.PENDING));
        assertEquals("تم التأكيد",
                UiStyle.arabicStatus(OrderStatus.CONFIRMED));
        assertEquals("قيد التحضير",
                UiStyle.arabicStatus(OrderStatus.PREPARING));
        assertEquals("جاهز",
                UiStyle.arabicStatus(OrderStatus.READY));
        assertEquals("في الطريق",
                UiStyle.arabicStatus(OrderStatus.OUT_FOR_DELIVERY));
        assertEquals("تم التوصيل",
                UiStyle.arabicStatus(OrderStatus.DELIVERED));
        assertEquals("ملغي",
                UiStyle.arabicStatus(OrderStatus.CANCELLED));
    }

    @Test
    void rtlShouldSetRightToLeftOrientation() {
        JPanel panel = new JPanel();

        UiStyle.rtl(panel);

        assertEquals(
                ComponentOrientation.RIGHT_TO_LEFT,
                panel.getComponentOrientation()
        );
    }

    @Test
    void primaryButtonShouldHaveExpectedStyle() {
        JButton button = UiStyle.button("تأكيد", true);

        assertEquals("تأكيد", button.getText());
        assertEquals(UiStyle.MEDIUM, button.getFont());
        assertEquals(UiStyle.ORANGE, button.getBackground());
        assertEquals(Color.WHITE, button.getForeground());
        assertFalse(button.isFocusPainted());
        assertEquals(
                Cursor.HAND_CURSOR,
                button.getCursor().getType()
        );
    }

    @Test
    void secondaryButtonShouldHaveExpectedStyle() {
        JButton button = UiStyle.button("رجوع", false);

        assertEquals(Color.WHITE, button.getBackground());
        assertEquals(UiStyle.ORANGE_DARK, button.getForeground());
    }

    @Test
    void imageWithoutMatchingResourceShouldReturnPlaceholder() {
        ImageIcon icon = UiStyle.image(
                "missing-test-image.png", 120, 80
        );

        assertNotNull(icon);
        assertNotNull(icon.getImage());
        assertEquals(120, icon.getIconWidth());
        assertEquals(80, icon.getIconHeight());

        assertTrue(
                icon.getImage() instanceof BufferedImage
        );
    }

    @Test
    void burgerImageWithoutResourceShouldReturnPlaceholder() {
        ImageIcon icon = UiStyle.image(
                "burger-test-missing.png", 100, 60
        );

        assertNotNull(icon);
        assertEquals(100, icon.getIconWidth());
        assertEquals(60, icon.getIconHeight());
    }
}
