package com.smartfood.notification;

import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class InAppNotificationServiceTest {
    @TempDir Path tempDir;

    @Test
    void notificationIsPersistedAndCanBeMarkedRead() {
        Path file = tempDir.resolve("notifications.tsv");
        User customer = new User(1, "customer", "1234", UserRole.CUSTOMER);
        InAppNotificationService service = new InAppNotificationService(file);

        service.notifyCustomer(customer, "تحديث القائمة", "تم تعديل الأسعار");

        InAppNotificationService reopened = new InAppNotificationService(file);
        assertEquals(1, reopened.unreadCount("customer"));
        assertEquals("تحديث القائمة", reopened.getForCustomer("customer").get(0).getTitle());
        assertEquals("تم تعديل الأسعار", reopened.getForCustomer("customer").get(0).getMessage());

        reopened.markAllRead("customer");
        assertEquals(0, new InAppNotificationService(file).unreadCount("customer"));
    }

    @Test
    void notificationIsOnlyVisibleToItsIntendedCustomer() {
        InAppNotificationService service = new InAppNotificationService(tempDir.resolve("notifications.tsv"));
        service.notifyCustomer(new User(1, "customer", "1234", UserRole.CUSTOMER), "طلب", "تم استلام الطلب");
        assertEquals(1, service.getForCustomer("customer").size());
        assertTrue(service.getForCustomer("anotherCustomer").isEmpty());
    }
}
