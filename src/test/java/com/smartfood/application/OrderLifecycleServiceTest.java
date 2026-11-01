
package com.smartfood.application;

import com.smartfood.domain.*;
import com.smartfood.notification.NotificationService;

import com.smartfood.notification.OrderObserver;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderLifecycleServiceTest {

    private Order order() {
        return new Order(
            1,
            new User(1, "u", "p", UserRole.CUSTOMER),
            new Restaurant(1, "R", true, "Nablus", 0),
            List.of(),
            new DeliveryAddress("Nablus", "Main")
        );
    }

    @Test
    void validTransitionsNotify() {
        Order o = order();

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        service.changeStatus(o, OrderStatus.CONFIRMED);
        service.changeStatus(o, OrderStatus.PREPARING);

        assertEquals(OrderStatus.PREPARING, o.getStatus());

        verify(n).notifyStatusChanged(
            eq(o),
            eq(OrderStatus.PENDING),
            eq(OrderStatus.CONFIRMED)
        );

        verify(n).notifyStatusChanged(
            eq(o),
            eq(OrderStatus.CONFIRMED),
            eq(OrderStatus.PREPARING)
        );

        verifyNoMoreInteractions(n);
    }

    @Test
    void outForDeliveryAndArrivalNotifyCustomer() {
        Order o = order();
        o.setStatus(OrderStatus.READY);

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        service.changeStatus(o, OrderStatus.OUT_FOR_DELIVERY);
        service.changeStatus(o, OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, o.getStatus());

        verify(n).notifyCustomer(
            o,
            "خرج طلبك للتوصيل وهو الآن في الطريق"
        );

        verify(n).notifyCustomer(
            o,
            "تم توصيل طلبك بنجاح"
        );
    }

    @Test
    void invalidTransitionsRejected() {
        Order o = order();

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        assertThrows(
            IllegalStateException.class,
            () -> service.changeStatus(o, OrderStatus.DELIVERED)
        );

        verifyNoInteractions(n);
    }

    @Test
    void deliveredCannotBeChanged() {
        Order o = order();
        o.setStatus(OrderStatus.DELIVERED);

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        assertThrows(
            IllegalStateException.class,
            () -> service.changeStatus(o, OrderStatus.PREPARING)
        );

        verifyNoInteractions(n);
    }

    @Test
    void nullOrderRejected() {
        OrderLifecycleService service =
            new OrderLifecycleService(mock(NotificationService.class));

        assertThrows(
            IllegalArgumentException.class,
            () -> service.changeStatus(null, OrderStatus.CONFIRMED)
        );
    }

    @Test
    void nullStatusRejected() {
        Order o = order();

        OrderLifecycleService service =
            new OrderLifecycleService(mock(NotificationService.class));

        assertThrows(
            IllegalArgumentException.class,
            () -> service.changeStatus(o, null)
        );
    }

    @Test
    void observerReceivesStatusChange() {
        Order o = order();

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        OrderObserver observer = mock(OrderObserver.class);
        service.addObserver(observer);

        service.changeStatus(o, OrderStatus.CONFIRMED);

        verify(observer).onStatusChanged(
            o,
            OrderStatus.PENDING,
            OrderStatus.CONFIRMED
        );
    }

    @Test
    void removedObserverDoesNotReceiveStatusChange() {
        Order o = order();

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        OrderObserver observer = mock(OrderObserver.class);

        service.addObserver(observer);
        service.removeObserver(observer);

        service.changeStatus(o, OrderStatus.CONFIRMED);

        verifyNoInteractions(observer);
    }

    @Test
    void illegalTransitionDoesNotNotifyObservers() {
        Order o = order();

        NotificationService n = mock(NotificationService.class);
        OrderLifecycleService service = new OrderLifecycleService(n);

        OrderObserver observer = mock(OrderObserver.class);
        service.addObserver(observer);

        assertThrows(
            IllegalStateException.class,
            () -> service.changeStatus(o, OrderStatus.DELIVERED)
        );

        verifyNoInteractions(observer);
        verifyNoInteractions(n);
    }
}
