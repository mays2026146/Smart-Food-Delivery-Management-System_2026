
package com.smartfood.delivery;

import com.smartfood.domain.*;
import com.smartfood.notification.NotificationService;
import com.smartfood.strategy.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DriverAssignmentServiceTest {

    private Order order() {
        User user = new User(
            1, "customer", "x", UserRole.CUSTOMER
        );

        Restaurant restaurant = new Restaurant(
            1, "R", true, "Nablus", 0
        );

        OrderItem item = new OrderItem(
            new MenuItem(1, "Test meal", 10, true), 1
        );

        return new Order(
            1,
            user,
            restaurant,
            List.of(item),
            new DeliveryAddress("Nablus", "Main")
        );
    }

    @Test
    void nearestEligibleDriverSelectedAndBusy() {
        Driver far = new Driver(
            "1", "Far", DriverType.CAR, 4, 5
        );

        Driver near = new Driver(
            "2", "Near", DriverType.MOTORCYCLE, 1, 10
        );

        NotificationService notification =
            mock(NotificationService.class);

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(far, near), notification
            );

        Order order = order();

        Driver assigned = service.assign(
            order, 3, new NearestDriverStrategy()
        );

        assertEquals("Near", assigned.getName());
        assertEquals(DriverStatus.BUSY, near.getStatus());
        assertEquals(DriverStatus.AVAILABLE, far.getStatus());

        verify(notification).notifyCustomer(
            eq(order),
            eq("تم تعيين السائق Near لطلبك")
        );

        verify(notification).notifyDriver(
            eq(order),
            eq("تم إسناد الطلب رقم 1 إليك")
        );
    }

    @Test
    void fastestEligibleDriverSelected() {
        Driver slow = new Driver(
            "1", "Slow", DriverType.CAR, 1, 15
        );

        Driver fast = new Driver(
            "2", "Fast", DriverType.MOTORCYCLE, 4, 5
        );

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(slow, fast),
                mock(NotificationService.class)
            );

        Driver assigned = service.assign(
            order(), 3, new FastestDriverStrategy()
        );

        assertEquals("Fast", assigned.getName());
        assertEquals(DriverStatus.BUSY, fast.getStatus());
        assertEquals(DriverStatus.AVAILABLE, slow.getStatus());
    }

    @Test
    void unavailableDriverRejected() {
        Driver driver = new Driver(
            "1", "Busy", DriverType.CAR, 1, 2
        );

        driver.setStatus(DriverStatus.BUSY);

        NotificationService notification =
            mock(NotificationService.class);

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(driver), notification
            );

        assertThrows(
            IllegalStateException.class,
            () -> service.assign(
                order(), 2, new FastestDriverStrategy()
            )
        );

        assertEquals(DriverStatus.BUSY, driver.getStatus());
        verifyNoInteractions(notification);
    }

    @Test
    void bicycleCannotTakeLongDistance() {
        Driver bicycle = new Driver(
            "1", "Bike", DriverType.BICYCLE, 1, 2
        );

        assertFalse(bicycle.canDeliver(8, 1));
    }

    @Test
    void negativeDistanceRejected() {
        NotificationService notification =
            mock(NotificationService.class);

        Driver driver = new Driver(
            "1", "Driver", DriverType.CAR, 1, 2
        );

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(driver), notification
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.assign(
                order(), -1, new NearestDriverStrategy()
            )
        );

        verifyNoInteractions(notification);
    }

    @Test
    void noEligibleDriverRejectedWithoutNotifications() {
        Driver bicycle = new Driver(
            "1", "Bike", DriverType.BICYCLE, 1, 2
        );

        NotificationService notification =
            mock(NotificationService.class);

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(bicycle), notification
            );

        assertThrows(
            IllegalStateException.class,
            () -> service.assign(
                order(), 8, new NearestDriverStrategy()
            )
        );

        assertEquals(
            DriverStatus.AVAILABLE,
            bicycle.getStatus()
        );

        verifyNoInteractions(notification);
    }

    @Test
    void nullOrderRejected() {
        NotificationService notification =
            mock(NotificationService.class);

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(),
                notification
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.assign(
                null, 2, new NearestDriverStrategy()
            )
        );

        verifyNoInteractions(notification);
    }

    @Test
    void nullStrategyRejected() {
        NotificationService notification =
            mock(NotificationService.class);

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(),
                notification
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.assign(order(), 2, null)
        );

        verifyNoInteractions(notification);
    }

    @Test
    void nullDriversListRejected() {
        assertThrows(
            NullPointerException.class,
            () -> new DriverAssignmentService(
                null,
                mock(NotificationService.class)
            )
        );
    }

    @Test
    void nullNotificationServiceRejected() {
        Driver driver = new Driver(
            "1", "Driver", DriverType.CAR, 1, 2
        );

        assertThrows(
            NullPointerException.class,
            () -> new DriverAssignmentService(
                List.of(driver), null
            )
        );
    }

    @Test
    void getDriversReturnsUnmodifiableList() {
        Driver driver = new Driver(
            "1", "Driver", DriverType.CAR, 1, 2
        );

        DriverAssignmentService service =
            new DriverAssignmentService(
                List.of(driver),
                mock(NotificationService.class)
            );

        List<Driver> drivers = service.getDrivers();

        assertEquals(1, drivers.size());
        assertSame(driver, drivers.get(0));

        assertThrows(
            UnsupportedOperationException.class,
            () -> drivers.add(
                new Driver(
                    "2", "Another",
                    DriverType.CAR, 1, 2
                )
            )
        );
    }
}
