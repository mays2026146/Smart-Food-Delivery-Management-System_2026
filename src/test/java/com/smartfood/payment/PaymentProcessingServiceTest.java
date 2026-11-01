package com.smartfood.payment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentProcessingServiceTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentProcessingService paymentProcessingService;

    @Test
    void processCashDelegatesToMockedPaymentService() {
        Payment expected = new Payment(12, 45.5, PaymentMethod.CASH);
        expected.setStatus(PaymentStatus.PAID);
        when(paymentService.processCash(12, 45.5)).thenReturn(expected);

        Payment actual = paymentProcessingService.processCash(12, 45.5);

        assertSame(expected, actual);
        verify(paymentService, times(1)).processCash(12, 45.5);
        verifyNoMoreInteractions(paymentService);
    }

    @Test
    void rejectsInvalidOrderIdWithoutCallingPaymentService() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentProcessingService.processCash(0, 20));
        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsInvalidAmountWithoutCallingPaymentService() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentProcessingService.processCash(12, 0));
        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsNonFiniteAmountWithoutCallingPaymentService() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentProcessingService.processCash(12, Double.NaN));
        verifyNoInteractions(paymentService);
    }
}
