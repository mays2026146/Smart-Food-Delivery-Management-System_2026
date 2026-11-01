package com.smartfood.domain;
import com.smartfood.application.ClockService; import com.smartfood.application.SystemClockService; import java.time.LocalDateTime; import java.util.Objects;
/** Validation rules for type-specific order requirements. */
public final class OrderTypeRules {
 private OrderTypeRules(){}
 public static void validate(OrderType type, LocalDateTime scheduledTime){validate(type,scheduledTime,new SystemClockService());}
 public static void validate(OrderType type,LocalDateTime scheduledTime,ClockService clock){Objects.requireNonNull(clock,"clock");if(type==null)throw new IllegalArgumentException("Order type is required");if(type==OrderType.SCHEDULED&&(scheduledTime==null||!scheduledTime.isAfter(clock.now())))throw new IllegalArgumentException("Scheduled orders require a future delivery time");}
}
