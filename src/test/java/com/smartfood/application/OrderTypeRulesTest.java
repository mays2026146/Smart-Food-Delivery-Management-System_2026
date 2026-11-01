package com.smartfood.application;
import com.smartfood.domain.*;import org.junit.jupiter.api.Test;import java.time.LocalDateTime;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
class OrderTypeRulesTest {
 @Test void scheduledOrderRequiresFutureTimeUsingMockClock(){ClockService clock=mock(ClockService.class);LocalDateTime now=LocalDateTime.of(2026,1,1,12,0);when(clock.now()).thenReturn(now);assertDoesNotThrow(()->OrderTypeRules.validate(OrderType.SCHEDULED,now.plusHours(1),clock));assertThrows(IllegalArgumentException.class,()->OrderTypeRules.validate(OrderType.SCHEDULED,now.minusMinutes(1),clock));verify(clock,times(2)).now();}
 @Test void standardOrderDoesNotRequireSchedule(){assertDoesNotThrow(()->OrderTypeRules.validate(OrderType.STANDARD,null));}
}
