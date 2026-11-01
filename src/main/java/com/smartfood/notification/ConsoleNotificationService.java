package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import java.nio.file.*;

/** Demo notification adapter: console/audit log plus persistent in-app customer notifications. */
public class ConsoleNotificationService implements NotificationService {
    private final InAppNotificationService inApp = new InAppNotificationService();

    @Override public void notifyCustomer(Order o,String m){
        publish("Customer",o,m);
        inApp.notifyOrderCustomer(o, titleFor(m), m);
    }
    @Override public void notifyRestaurant(Order o,String m){publish("Restaurant",o,m);}
    @Override public void notifyDriver(Order o,String m){publish("Driver",o,m);}
    @Override public void notifyStatusChanged(Order o,OrderStatus p,OrderStatus c){
        String message="تغيرت حالة الطلب: "+p+" → "+c;
        notifyCustomer(o,message);
        notifyRestaurant(o,message);
    }
    private String titleFor(String message) {
        if (message.contains("سائق")) return "تحديث السائق";
        if (message.contains("خرج للتوصيل")) return "طلبك خرج للتوصيل";
        if (message.contains("توصيل") || message.contains("DELIVERED")) return "تحديث التوصيل";
        if (message.contains("حالة الطلب")) return "تحديث حالة الطلب";
        if (message.contains("إلغاء")) return "إلغاء الطلب";
        return "إشعار جديد بخصوص طلبك";
    }
    private void publish(String audience,Order order,String message){
        String line="["+audience+" notification] Order #"+order.getId()+": "+message;
        System.out.println(line);
        try{Path dir=Path.of("data");Files.createDirectories(dir);Files.writeString(dir.resolve("notifications.log"),line+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(Exception ex){System.err.println("Could not persist notification: "+ex.getMessage());}
    }
}
