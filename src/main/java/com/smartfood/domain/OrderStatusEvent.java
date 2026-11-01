package com.smartfood.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A timestamped entry in an order's status timeline. */
public final class OrderStatusEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    private final OrderStatus status;
    private final LocalDateTime timestamp;
    private final String note;
    public OrderStatusEvent(OrderStatus status, LocalDateTime timestamp, String note) {
        this.status = status; this.timestamp = timestamp; this.note = note == null ? "" : note;
    }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getNote() { return note; }
}
