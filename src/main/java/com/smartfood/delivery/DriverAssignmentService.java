package com.smartfood.delivery;

import com.smartfood.domain.*;
import com.smartfood.notification.NotificationService;
import com.smartfood.strategy.DriverSelectionStrategy;
import java.util.*;

/** Assigns an available, capable driver and atomically marks that driver busy. */
public class DriverAssignmentService {
    private final List<Driver> drivers;
    private final NotificationService notifications;
    public DriverAssignmentService(List<Driver> drivers, NotificationService notifications) {
        this.drivers = new ArrayList<>(Objects.requireNonNull(drivers));
        this.notifications = Objects.requireNonNull(notifications);
    }
    public synchronized Driver assign(Order order, double distanceKm, DriverSelectionStrategy strategy) {
        if (order == null || strategy == null) throw new IllegalArgumentException("Order and strategy are required");
        if (distanceKm < 0 || !Double.isFinite(distanceKm)) throw new IllegalArgumentException("Distance must be a non-negative number");
        Driver driver = strategy.select(Collections.unmodifiableList(drivers), order, distanceKm);
        if (driver == null || driver.getStatus() != DriverStatus.AVAILABLE || !driver.canDeliver(distanceKm, order.getTotalItemCount()))
            throw new IllegalStateException("لا يوجد سائق متفرغ ومناسب لهذا الطلب حالياً");
        driver.setStatus(DriverStatus.BUSY);
        notifications.notifyCustomer(order, "تم تعيين السائق " + driver.getName() + " لطلبك");
        notifications.notifyDriver(order, "تم إسناد الطلب رقم " + order.getId() + " إليك");
        return driver;
    }
    public synchronized List<Driver> getDrivers() { return Collections.unmodifiableList(new ArrayList<>(drivers)); }
}
