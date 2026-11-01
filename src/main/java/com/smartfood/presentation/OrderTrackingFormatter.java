
package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import com.smartfood.domain.OrderStatusEvent;

import java.time.format.DateTimeFormatter;

public final class OrderTrackingFormatter {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private OrderTrackingFormatter() {
    }

    public static String formatTimeline(Order order) {
        StringBuilder builder = new StringBuilder("مراحل الطلب\n\n");

        for (OrderStatusEvent event : order.getStatusHistory()) {
            builder.append("● ")
                    .append(UiStyle.arabicStatus(event.getStatus()))
                    .append("\n   ")
                    .append(event.getTimestamp().format(FORMATTER))
                    .append("\n   ")
                    .append(event.getNote())
                    .append("\n\n");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            builder.append("تم إلغاء الطلب.");
        }

        return builder.toString();
    }
}
