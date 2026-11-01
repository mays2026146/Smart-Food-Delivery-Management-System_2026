package com.smartfood.payment;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class CashPaymentServiceTest {
 @Test void validCashPaymentIsPaid(){Payment p=new CashPaymentService().processCash(1,35.5);assertEquals(PaymentStatus.PAID,p.getStatus());assertEquals(PaymentMethod.CASH,p.getMethod());}
 @Test void invalidCashPaymentRejected(){assertThrows(IllegalArgumentException.class,()->new CashPaymentService().processCash(0,10));assertThrows(IllegalArgumentException.class,()->new CashPaymentService().processCash(1,0));}
}
